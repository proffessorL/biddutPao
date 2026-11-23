package com.biddutpao.biddutpao.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.domain.TransactionType;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.exception.InsufficientBalanceException;
import com.biddutpao.biddutpao.repository.LedgerRepository;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import com.biddutpao.biddutpao.repository.TradeRepository;
import com.biddutpao.biddutpao.repository.WalletRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class WalletServiceTest {

    @Autowired
    private WalletService walletService;
    @Autowired
    private ProsumerRepository prosumerRepository;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private LedgerRepository ledgerRepository;
    @Autowired
    private TradeRepository tradeRepository;

    private Prosumer buyer;
    private Prosumer seller;

    @BeforeEach
    void setUp() {
        buyer = prosumerRepository.save(prosumer("Buyer One", "BP-BUY-1"));
        seller = prosumerRepository.save(prosumer("Seller One", "BP-SEL-1"));
        walletRepository.save(wallet(buyer, new BigDecimal("1000.00")));
        walletRepository.save(wallet(seller, new BigDecimal("500.00")));
    }

    @Test
    void topUpIncreasesBalanceAndLogsLedger() {
        Wallet wallet = walletService.topUp(buyer.getId(), new BigDecimal("250.00"), "bKash");

        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("1250.00");
        assertThat(ledgerRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId()))
                .first()
                .satisfies(entry -> {
                    assertThat(entry.getType()).isEqualTo(TransactionType.TOPUP);
                    assertThat(entry.getAmount()).isEqualByComparingTo("250.00");
                });
    }

    @Test
    void withdrawDecreasesBalance() {
        Wallet wallet = walletService.withdraw(buyer.getId(), new BigDecimal("300.00"));

        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("700.00");
    }

    @Test
    void withdrawFailsOnInsufficientBalance() {
        assertThatThrownBy(() -> walletService.withdraw(buyer.getId(), new BigDecimal("2000.00")))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    @Test
    void lockEscrowMovesAvailableToLocked() {
        Wallet wallet = walletService.lockEscrow(buyer.getId(), new BigDecimal("200.00"), "TRD-1");

        assertThat(wallet.getAvailableBalance()).isEqualByComparingTo("800.00");
        assertThat(wallet.getLockedEscrow()).isEqualByComparingTo("200.00");
    }

    @Test
    void lockEscrowFailsOnInsufficientBalance() {
        assertThatThrownBy(() -> walletService.lockEscrow(buyer.getId(), new BigDecimal("5000.00"), "TRD-2"))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    @Test
    void settleEscrowReleasesLockedFundsToSeller() {
        walletService.lockEscrow(buyer.getId(), new BigDecimal("150.00"), "TRD-SETTLE");
        Trade trade = tradeRepository.save(escrowLockedTrade(new BigDecimal("150.00")));

        walletService.settleEscrow(trade.getId());

        Wallet refreshedBuyer = walletRepository.findByProsumerId(buyer.getId()).orElseThrow();
        Wallet refreshedSeller = walletRepository.findByProsumerId(seller.getId()).orElseThrow();
        assertThat(refreshedBuyer.getLockedEscrow()).isEqualByComparingTo("0.00");
        assertThat(refreshedSeller.getAvailableBalance()).isEqualByComparingTo("650.00");
    }

    @Test
    void refundEscrowReturnsLockedFundsToBuyer() {
        walletService.lockEscrow(buyer.getId(), new BigDecimal("120.00"), "TRD-REFUND");
        Trade trade = tradeRepository.save(escrowLockedTrade(new BigDecimal("120.00")));

        walletService.refundEscrow(trade.getId(), new BigDecimal("120.00"));

        Wallet refreshedBuyer = walletRepository.findByProsumerId(buyer.getId()).orElseThrow();
        assertThat(refreshedBuyer.getLockedEscrow()).isEqualByComparingTo("0.00");
        assertThat(refreshedBuyer.getAvailableBalance()).isEqualByComparingTo("1000.00");
    }

    private Prosumer prosumer(String name, String nodeId) {
        Prosumer prosumer = new Prosumer();
        prosumer.setFullName(name);
        prosumer.setNodeId(nodeId);
        prosumer.setCurrentSurplusKwh(new BigDecimal("50.000"));
        return prosumer;
    }

    private Wallet wallet(Prosumer prosumer, BigDecimal balance) {
        Wallet wallet = new Wallet();
        wallet.setProsumer(prosumer);
        wallet.setAvailableBalance(balance);
        return wallet;
    }

    private Trade escrowLockedTrade(BigDecimal amount) {
        Trade trade = new Trade();
        trade.setTradeCode("TRD-" + System.nanoTime());
        trade.setBuyer(buyer);
        trade.setSeller(seller);
        trade.setQuantityKwh(new BigDecimal("10.000"));
        trade.setUnitTariff(new BigDecimal("10.0000"));
        trade.setTotalAmount(amount);
        trade.setStatus(TradeStatus.ESCROW_LOCKED);
        return trade;
    }
}
