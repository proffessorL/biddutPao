package com.biddutpao.biddutpao.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.ListingStatus;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import com.biddutpao.biddutpao.web.dto.CreateListingRequest;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class MarketplaceServiceTest {

    @Autowired
    private MarketplaceService marketplaceService;
    @Autowired
    private ProsumerRepository prosumerRepository;

    private Prosumer seller;

    @BeforeEach
    void setUp() {
        seller = prosumerRepository.save(prosumer("Seller One", "BP-SEL-1", new BigDecimal("100.000")));
    }

    @Test
    void createListingReservesSurplusAndActivatesListing() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.SOLAR_PV, new BigDecimal("25.000"),
                        new BigDecimal("9.5000"), LocalTime.of(9, 0), LocalTime.of(17, 0)));

        assertThat(listing.getStatus()).isEqualTo(ListingStatus.ACTIVE);
        assertThat(listing.getAvailableKwh()).isEqualByComparingTo("25.000");
        assertThat(prosumerRepository.findById(seller.getId()).orElseThrow().getCurrentSurplusKwh())
                .isEqualByComparingTo("75.000");
    }

    @Test
    void createListingFailsWhenSurplusTooLow() {
        assertThatThrownBy(() -> marketplaceService.createListing(seller.getId(),
                new CreateListingRequest(EnergySource.HYDRO, new BigDecimal("500.000"),
                        new BigDecimal("8.0000"), null, null)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void getActiveListingsFiltersBySourceAndPrice() {
        marketplaceService.createListing(seller.getId(),
                request(EnergySource.SOLAR_PV, "10.000", "9.0000"));
        marketplaceService.createListing(seller.getId(),
                request(EnergySource.BIOMASS, "10.000", "7.0000"));
        marketplaceService.createListing(seller.getId(),
                request(EnergySource.SOLAR_PV, "10.000", "12.0000"));

        List<EnergyListing> solarUnderTen =
                marketplaceService.getActiveListings(EnergySource.SOLAR_PV, new BigDecimal("10.0000"));

        assertThat(solarUnderTen).hasSize(1);
        assertThat(solarUnderTen.get(0).getUnitTariff()).isEqualByComparingTo("9.0000");
    }

    @Test
    void cancelListingRestoresSurplusAndDeactivatesListing() {
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                request(EnergySource.BATTERY_BANK, "30.000", "10.0000"));

        marketplaceService.cancelListing(seller.getId(), listing.getId());

        assertThat(marketplaceService.getActiveListings(null, null))
                .noneMatch(l -> l.getId().equals(listing.getId()));
        assertThat(prosumerRepository.findById(seller.getId()).orElseThrow().getCurrentSurplusKwh())
                .isEqualByComparingTo("100.000");
    }

    @Test
    void cancelListingFailsForNonSeller() {
        Prosumer stranger = prosumerRepository.save(prosumer("Stranger", "BP-STR-1", new BigDecimal("10.000")));
        EnergyListing listing = marketplaceService.createListing(seller.getId(),
                request(EnergySource.SOLAR_PV, "10.000", "9.0000"));

        assertThatThrownBy(() -> marketplaceService.cancelListing(stranger.getId(), listing.getId()))
                .isInstanceOf(IllegalStateException.class);
    }

    private Prosumer prosumer(String name, String nodeId, BigDecimal surplus) {
        Prosumer prosumer = new Prosumer();
        prosumer.setFullName(name);
        prosumer.setNodeId(nodeId);
        prosumer.setCurrentSurplusKwh(surplus);
        return prosumer;
    }

    private CreateListingRequest request(EnergySource source, String kwh, String tariff) {
        return new CreateListingRequest(source, new BigDecimal(kwh), new BigDecimal(tariff), null, null);
    }
}
