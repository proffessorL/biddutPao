package com.biddutpao.biddutpao.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.ListingStatus;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.exception.InsufficientBalanceException;
import com.biddutpao.biddutpao.exception.ListingUnavailableException;
import com.biddutpao.biddutpao.repository.EnergyListingRepository;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import com.biddutpao.biddutpao.repository.TradeRepository;
import com.biddutpao.biddutpao.repository.WalletRepository;
import com.biddutpao.biddutpao.web.dto.CreateListingRequest;
import com.biddutpao.biddutpao.web.dto.TradeReceiptDto;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class TradeServiceTest {

    @Autowired
    private TradeService tradeService;
    @Autowired
    private MarketplaceService marketplaceService;
    @Autowired
    private ProsumerRepository prosumerRepository;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private EnergyListingRepository listingRepository;
    @Autowired
    private TradeRepository tradeRepository;

    private Prosumer buyer;
    private Prosumer seller;

    @BeforeEach
    void setUp() {
        buyer = prosumerRepository.save(prosumer("Buyer One", "BP-BUY-1"));
        seller = prosumerRepository.save(prosumer("Seller One", "BP-SEL-1"));
        walletRepository.save(wallet(buyer, new BigDecimal("100.00")));
        walletRepository.save(wallet(seller, new BigDecimal("500.00")));
    }

    @Test
    void executePurchaseLocksEscrowAndCreatesTrade() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.SOLAR_PV, new BigDecimal("50.000"),
                        new BigDecimal("10.0000"), null, null));

        Trade trade = tradeService.executePurchase(buyer.getId(), listing.getId(), new BigDecimal("5.000"));

        assertThat(trade.getStatus()).isEqualTo(TradeStatus.ESCROW_LOCKED);
        assertThat(trade.getTotalAmount()).isEqualByComparingTo("50.0000");
        assertThat(trade.getTransactionHash()).isNotNull();
        assertThat(trade.getTradeCode()).startsWith("TRD-");

        Wallet buyerWallet = walletRepository.findByProsumerId(buyer.getId()).orElseThrow();
        assertThat(buyerWallet.getAvailableBalance()).isEqualByComparingTo("50.00");
        assertThat(buyerWallet.getLockedEscrow()).isEqualByComparingTo("50.00");

        EnergyListing reloaded = listingRepository.findById(listing.getId()).orElseThrow();
        assertThat(reloaded.getAvailableKwh()).isEqualByComparingTo("45.000");
        assertThat(reloaded.getStatus()).isEqualTo(ListingStatus.ACTIVE);
    }

    @Test
    void executePurchaseCompletesListingWhenFullyBought() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.BATTERY_BANK, new BigDecimal("5.000"),
                        new BigDecimal("10.0000"), null, null));

        tradeService.executePurchase(buyer.getId(), listing.getId(), new BigDecimal("5.000"));

        EnergyListing reloaded = listingRepository.findById(listing.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(ListingStatus.COMPLETED);
    }

    @Test
    void executePurchaseFailsWhenBuyerCannotAfford() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.SOLAR_PV, new BigDecimal("50.000"),
                        new BigDecimal("10.0000"), null, null));

        assertThatThrownBy(() -> tradeService.executePurchase(buyer.getId(), listing.getId(),
                new BigDecimal("50.000")))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    @Test
    void executePurchaseFailsWhenListingUnavailable() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.SOLAR_PV, new BigDecimal("5.000"),
                        new BigDecimal("10.0000"), null, null));

        assertThatThrownBy(() -> tradeService.executePurchase(buyer.getId(), listing.getId(),
                new BigDecimal("50.000")))
                .isInstanceOf(ListingUnavailableException.class);
    }

    @Test
    void receiptContainsFullSettlementProof() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.SOLAR_PV, new BigDecimal("50.000"),
                        new BigDecimal("10.0000"), null, null));
        Trade trade = tradeService.executePurchase(buyer.getId(), listing.getId(), new BigDecimal("5.000"));

        TradeReceiptDto receipt = tradeService.getTradeReceipt(trade.getId());

        assertThat(receipt.tradeCode()).isEqualTo(trade.getTradeCode());
        assertThat(receipt.buyerName()).isEqualTo("Buyer One");
        assertThat(receipt.sellerName()).isEqualTo("Seller One");
        assertThat(receipt.source()).isEqualTo(EnergySource.SOLAR_PV);
        assertThat(receipt.totalAmount()).isEqualByComparingTo("50.0000");
        assertThat(receipt.status()).isEqualTo(TradeStatus.ESCROW_LOCKED);
        assertThat(receipt.transactionHash()).isNotNull();
    }

    private Prosumer prosumer(String name, String nodeId) {
        Prosumer prosumer = new Prosumer();
        prosumer.setFullName(name);
        prosumer.setNodeId(nodeId);
        prosumer.setCurrentSurplusKwh(new BigDecimal("100.000"));
        return prosumer;
    }

    private Wallet wallet(Prosumer prosumer, BigDecimal balance) {
        Wallet wallet = new Wallet();
        wallet.setProsumer(prosumer);
        wallet.setAvailableBalance(balance);
        return wallet;
    }
}
