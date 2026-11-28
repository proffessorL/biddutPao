package com.biddutpao.biddutpao.service;

import com.biddutpao.biddutpao.domain.LedgerEntry;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.domain.TransactionType;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.exception.InsufficientBalanceException;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.repository.LedgerRepository;
import com.biddutpao.biddutpao.repository.TradeRepository;
import com.biddutpao.biddutpao.repository.WalletRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private static final BigDecimal FEE_PERCENT = new BigDecimal("0.0000"); // 0% platform fee in demo mode

    private final WalletRepository walletRepository;
    private final LedgerRepository ledgerRepository;
    private final TradeRepository tradeRepository;

    public WalletService(WalletRepository walletRepository, LedgerRepository ledgerRepository,
            TradeRepository tradeRepository) {
        this.walletRepository = walletRepository;
        this.ledgerRepository = ledgerRepository;
        this.tradeRepository = tradeRepository;
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(Long prosumerId) {
        return requireWallet(prosumerId);
    }

    @Transactional(readOnly = true)
    public List<LedgerEntry> getLedger(Long walletId) {
        return ledgerRepository.findByWalletIdOrderByCreatedAtDesc(walletId);
    }

    @Transactional
    public Wallet topUp(Long prosumerId, BigDecimal amount, String paymentRail) {
        Wallet wallet = requireWallet(prosumerId);
        requirePositive(amount, "Top-up amount must be positive");
        wallet.setAvailableBalance(wallet.getAvailableBalance().add(amount));
        logLedger(wallet, TransactionType.TOPUP, amount, paymentRail, "Top-up via " + paymentRail);
        return wallet;
    }

    @Transactional
    public Wallet withdraw(Long prosumerId, BigDecimal amount) {
        Wallet wallet = requireWallet(prosumerId);
        requirePositive(amount, "Withdrawal amount must be positive");
        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance: available " + wallet.getAvailableBalance() + ", requested " + amount);
        }
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        logLedger(wallet, TransactionType.WITHDRAW, amount, "withdraw-" + System.currentTimeMillis(),
                "Cash withdrawal");
        return wallet;
    }

    @Transactional
    public Wallet lockEscrow(Long buyerId, BigDecimal amount, String tradeRef) {
        Wallet wallet = requireWallet(buyerId);
        requirePositive(amount, "Escrow amount must be positive");
        if (wallet.getAvailableBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance to lock escrow: available " + wallet.getAvailableBalance() + ", requested " + amount);
        }
        wallet.setAvailableBalance(wallet.getAvailableBalance().subtract(amount));
        wallet.setLockedEscrow(wallet.getLockedEscrow().add(amount));
        logLedger(wallet, TransactionType.ESCROW_LOCK, amount, tradeRef,
                "Escrow locked for trade " + tradeRef);
        return wallet;
    }

    @Transactional
    public void settleEscrow(Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + tradeId));
        if (trade.getStatus() != TradeStatus.ESCROW_LOCKED) {
            throw new IllegalStateException("Trade " + tradeId + " is already " + trade.getStatus());
        }

        Wallet buyerWallet = requireWallet(trade.getBuyer().getId());
        Wallet sellerWallet = requireWallet(trade.getSeller().getId());
        BigDecimal amount = trade.getTotalAmount();

        if (buyerWallet.getLockedEscrow().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Locked escrow " + buyerWallet.getLockedEscrow() + " cannot cover settlement " + amount
                            + " for trade " + tradeId);
        }

        BigDecimal fee = amount.multiply(FEE_PERCENT).setScale(4, RoundingMode.HALF_UP);
        BigDecimal sellerCredit = amount.subtract(fee);

        buyerWallet.setLockedEscrow(buyerWallet.getLockedEscrow().subtract(amount));
        sellerWallet.setAvailableBalance(sellerWallet.getAvailableBalance().add(sellerCredit));

        logLedger(buyerWallet, TransactionType.ESCROW_RELEASE, amount, trade.getTradeCode(),
                "Escrow released for trade " + trade.getTradeCode());
        if (fee.signum() > 0) {
            logLedger(sellerWallet, TransactionType.ESCROW_RELEASE, fee.negate(), trade.getTradeCode() + "-fee",
                    "Platform fee on trade " + trade.getTradeCode());
        }

        trade.setStatus(TradeStatus.COMPLETED);
        trade.setSettledAt(Instant.now());
    }

    @Transactional
    public void refundEscrow(Long tradeId, BigDecimal amount) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new ResourceNotFoundException("Trade not found: " + tradeId));
        Wallet buyerWallet = requireWallet(trade.getBuyer().getId());
        requirePositive(amount, "Refund amount must be positive");
        if (buyerWallet.getLockedEscrow().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Locked escrow " + buyerWallet.getLockedEscrow() + " cannot cover refund " + amount
                            + " for trade " + tradeId);
        }
        buyerWallet.setLockedEscrow(buyerWallet.getLockedEscrow().subtract(amount));
        buyerWallet.setAvailableBalance(buyerWallet.getAvailableBalance().add(amount));
        logLedger(buyerWallet, TransactionType.ESCROW_REFUND, amount, trade.getTradeCode(),
                "Escrow refunded for trade " + trade.getTradeCode());
    }

    private Wallet requireWallet(Long prosumerId) {
        return walletRepository.findByProsumerId(prosumerId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for prosumer id " + prosumerId));
    }

    private void logLedger(Wallet wallet, TransactionType type, BigDecimal amount, String referenceId,
            String description) {
        LedgerEntry entry = new LedgerEntry(wallet, type, amount, referenceId, description);
        ledgerRepository.save(entry);
    }

    private void requirePositive(BigDecimal amount, String message) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(message);
        }
    }


}
