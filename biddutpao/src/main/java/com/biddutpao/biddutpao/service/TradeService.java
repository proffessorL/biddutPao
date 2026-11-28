package com.biddutpao.biddutpao.service;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.ListingStatus;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.exception.InsufficientBalanceException;
import com.biddutpao.biddutpao.exception.ListingUnavailableException;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.repository.EnergyListingRepository;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import com.biddutpao.biddutpao.repository.TradeRepository;
import com.biddutpao.biddutpao.web.dto.TradeReceiptDto;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradeService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final EnergyListingRepository listingRepository;
    private final TradeRepository tradeRepository;
    private final ProsumerRepository prosumerRepository;
    private final WalletService walletService;

    public TradeService(EnergyListingRepository listingRepository, TradeRepository tradeRepository,
            ProsumerRepository prosumerRepository, WalletService walletService) {
        this.listingRepository = listingRepository;
        this.tradeRepository = tradeRepository;
        this.prosumerRepository = prosumerRepository;
        this.walletService = walletService;
    }

    @Transactional
    public Trade executePurchase(Long buyerId, Long listingId, BigDecimal requestedKwh) {
        EnergyListing listing = listingRepository.findByIdForUpdate(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + listingId));
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new ListingUnavailableException("Listing " + listingId + " is " + listing.getStatus());
        }
        requirePositive(requestedKwh, "Requested kWh must be positive");
        if (listing.getAvailableKwh().compareTo(requestedKwh) < 0) {
            throw new ListingUnavailableException(
                    "Only " + listing.getAvailableKwh() + " kWh available, requested " + requestedKwh);
        }

        Prosumer buyer = prosumerRepository.findById(buyerId)
                .orElseThrow(() -> new ResourceNotFoundException("Prosumer not found: " + buyerId));
        BigDecimal totalAmount = listing.getUnitTariff().multiply(requestedKwh);

        walletService.lockEscrow(buyerId, totalAmount, "listing-" + listingId);

        listing.setAvailableKwh(listing.getAvailableKwh().subtract(requestedKwh));
        if (listing.getAvailableKwh().signum() == 0) {
            listing.setStatus(ListingStatus.COMPLETED);
        }

        Trade trade = new Trade();
        trade.setTradeCode(generateTradeCode());
        trade.setBuyer(buyer);
        trade.setSeller(listing.getSeller());
        trade.setListing(listing);
        trade.setQuantityKwh(requestedKwh);
        trade.setUnitTariff(listing.getUnitTariff());
        trade.setTotalAmount(totalAmount);
        trade.setStatus(TradeStatus.ESCROW_LOCKED);
        trade.setTransactionHash(generateTransactionHash());
        return tradeRepository.save(trade);
    }

    @Transactional(readOnly = true)
    public TradeReceiptDto getTradeReceipt(Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + tradeId));
        return toReceipt(trade);
    }

    @Transactional(readOnly = true)
    public TradeReceiptDto getTradeReceiptByCode(String code) {
        Trade trade = tradeRepository.findByTradeCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + code));
        return toReceipt(trade);
    }

    @Transactional(readOnly = true)
    public List<TradeReceiptDto> getSettlementReceipts(Long prosumerId) {
        return tradeRepository.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(prosumerId, prosumerId)
                .stream()
                .map(this::toReceipt)
                .toList();
    }

    private TradeReceiptDto toReceipt(Trade trade) {
        return new TradeReceiptDto(
                trade.getTradeCode(),
                trade.getBuyer().getFullName(),
                trade.getSeller().getFullName(),
                trade.getListing() == null ? null : trade.getListing().getSource(),
                trade.getQuantityKwh(),
                trade.getUnitTariff(),
                trade.getTotalAmount(),
                trade.getStatus(),
                trade.getTransactionHash(),
                trade.getCreatedAt(),
                trade.getSettledAt());
    }

    @Transactional(readOnly = true)
    public List<Trade> getActiveTrades() {
        return tradeRepository.findByStatusInOrderByCreatedAtDesc(
                List.of(TradeStatus.ESCROW_LOCKED, TradeStatus.DELIVERING));
    }

    @Transactional
    public Trade settleTrade(Long tradeId) {
        walletService.settleEscrow(tradeId);
        return tradeRepository.findById(tradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + tradeId));
    }

    @Transactional
    public Trade refundTrade(Long tradeId, BigDecimal amount) {
        walletService.refundEscrow(tradeId, amount);
        return tradeRepository.findById(tradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + tradeId));
    }

    private void requirePositive(BigDecimal amount, String message) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private String generateTradeCode() {
        String code;
        do {
            code = "TRD-" + (1000 + SECURE_RANDOM.nextInt(9000));
        } while (tradeRepository.findByTradeCode(code).isPresent());
        return code;
    }

    private String generateTransactionHash() {
        byte[] raw = new byte[32];
        SECURE_RANDOM.nextBytes(raw);
        return IntStream.range(0, raw.length)
                .mapToObj(i -> String.format("%02x", raw[i]))
                .collect(Collectors.joining());
    }
}
