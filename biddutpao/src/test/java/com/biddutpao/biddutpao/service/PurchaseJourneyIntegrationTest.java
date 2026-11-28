package com.biddutpao.biddutpao.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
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
class PurchaseJourneyIntegrationTest {

    @Autowired
    private MarketplaceService marketplaceService;
    @Autowired
    private TradeService tradeService;
    @Autowired
    private ProsumerRepository prosumerRepository;
    @Autowired
    private WalletRepository walletRepository;

    private Prosumer buyer;
    private Prosumer seller;

    @BeforeEach
    void setUp() {
        buyer = prosumerRepository.save(prosumer("Journey Buyer", "BP-JRN-BUY"));
        seller = prosumerRepository.save(prosumer("Journey Seller", "BP-JRN-SELL"));
        walletRepository.save(wallet(buyer, new BigDecimal("500.00")));
        walletRepository.save(wallet(seller, new BigDecimal("100.00")));
    }

    @Test
    void listingToPurchaseToSettlementProducesReceipt() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.SOLAR_PV, new BigDecimal("10.000"),
                        new BigDecimal("9.0000"), null, null));

        Trade trade = tradeService.executePurchase(buyer.getId(), listing.getId(), new BigDecimal("5.000"));
        assertThat(trade.getStatus()).isEqualTo(TradeStatus.ESCROW_LOCKED);

        Wallet buyerAfterLock = walletRepository.findByProsumerId(buyer.getId()).orElseThrow();
        assertThat(buyerAfterLock.getAvailableBalance()).isEqualByComparingTo("455.00");
        assertThat(buyerAfterLock.getLockedEscrow()).isEqualByComparingTo("45.00");

        tradeService.settleTrade(trade.getId());

        Wallet buyerAfterSettle = walletRepository.findByProsumerId(buyer.getId()).orElseThrow();
        Wallet sellerAfterSettle = walletRepository.findByProsumerId(seller.getId()).orElseThrow();
        assertThat(buyerAfterSettle.getLockedEscrow()).isEqualByComparingTo("0.00");
        assertThat(buyerAfterSettle.getAvailableBalance()).isEqualByComparingTo("455.00");
        assertThat(sellerAfterSettle.getAvailableBalance()).isEqualByComparingTo("145.00");

        TradeReceiptDto receipt = tradeService.getTradeReceipt(trade.getId());
        assertThat(receipt.status()).isEqualTo(TradeStatus.COMPLETED);
        assertThat(receipt.buyerName()).isEqualTo("Journey Buyer");
        assertThat(receipt.sellerName()).isEqualTo("Journey Seller");
        assertThat(receipt.totalAmount()).isEqualByComparingTo("45.0000");
        assertThat(receipt.transactionHash()).isNotBlank();
        assertThat(receipt.settledAt()).isNotNull();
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
