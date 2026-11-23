package com.biddutpao.biddutpao.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.biddutpao.biddutpao.domain.Prosumer;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RepositoryContextTest {

    @Autowired
    private ProsumerRepository prosumerRepository;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private LedgerRepository ledgerRepository;
    @Autowired
    private EnergyListingRepository energyListingRepository;
    @Autowired
    private TradeRepository tradeRepository;
    @Autowired
    private NodeTelemetryRepository nodeTelemetryRepository;

    @Test
    void allSixRepositoriesBootstrapAgainstH2() {
        assertThat(prosumerRepository).isNotNull();
        assertThat(walletRepository).isNotNull();
        assertThat(ledgerRepository).isNotNull();
        assertThat(energyListingRepository).isNotNull();
        assertThat(tradeRepository).isNotNull();
        assertThat(nodeTelemetryRepository).isNotNull();
    }

    @Test
    void prosumerPersistsAndReadsBack() {
        Prosumer prosumer = new Prosumer();
        prosumer.setFullName("Smoke Tester");
        prosumer.setNodeId("BP-SMOKE-1");
        prosumer.setCurrentSurplusKwh(new BigDecimal("10.000"));
        Prosumer saved = prosumerRepository.save(prosumer);

        assertThat(prosumerRepository.findById(saved.getId())).isPresent();
        assertThat(prosumerRepository.findByNodeId("BP-SMOKE-1")).isPresent();
    }
}
