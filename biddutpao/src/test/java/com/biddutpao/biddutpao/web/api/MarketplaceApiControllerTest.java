package com.biddutpao.biddutpao.web.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.ListingStatus;
import com.biddutpao.biddutpao.exception.ListingUnavailableException;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.service.MarketplaceService;
import com.biddutpao.biddutpao.web.dto.CreateListingRequest;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MarketplaceApiController.class)
@AutoConfigureMockMvc(addFilters = false)
class MarketplaceApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarketplaceService marketplaceService;

    @Test
    void getActiveListingsReturnsList() throws Exception {
        EnergyListing listing = new EnergyListing();
        listing.setId(1L);
        listing.setSource(EnergySource.SOLAR_PV);
        listing.setTotalKwh(new BigDecimal("100"));
        listing.setAvailableKwh(new BigDecimal("50"));
        listing.setUnitTariff(new BigDecimal("9.50"));
        listing.setStatus(ListingStatus.ACTIVE);

        when(marketplaceService.getActiveListings(null, null)).thenReturn(List.of(listing));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].source").value("SOLAR_PV"))
                .andExpect(jsonPath("$[0].unitTariff").value(9.50));
    }

    @Test
    void getActiveListingsWithSourceFilter() throws Exception {
        when(marketplaceService.getActiveListings(EnergySource.SOLAR_PV, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/listings").param("source", "SOLAR_PV"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void createListingReturnsCreated() throws Exception {
        EnergyListing created = new EnergyListing();
        created.setId(1L);
        created.setSource(EnergySource.SOLAR_PV);
        created.setTotalKwh(new BigDecimal("100"));
        created.setAvailableKwh(new BigDecimal("100"));
        created.setUnitTariff(new BigDecimal("9.50"));
        created.setStatus(ListingStatus.ACTIVE);

        when(marketplaceService.createListing(anyLong(), any(CreateListingRequest.class)))
                .thenReturn(created);

        mockMvc.perform(post("/api/listings")
                        .param("prosumerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source\":\"SOLAR_PV\",\"totalKwh\":100,\"unitTariff\":9.50}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("SOLAR_PV"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createListingWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .param("prosumerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source\":\"INVALID\",\"totalKwh\":-1,\"unitTariff\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getListingByIdReturnsListing() throws Exception {
        EnergyListing listing = new EnergyListing();
        listing.setId(1L);
        listing.setSource(EnergySource.BATTERY_BANK);
        listing.setAvailableKwh(new BigDecimal("25"));

        when(marketplaceService.getListingById(1L)).thenReturn(listing);

        mockMvc.perform(get("/api/listings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.source").value("BATTERY_BANK"));
    }

    @Test
    void getListingByIdNotFoundReturns404() throws Exception {
        when(marketplaceService.getListingById(999L))
                .thenThrow(new ResourceNotFoundException("Listing not found: 999"));

        mockMvc.perform(get("/api/listings/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelListingReturnsOk() throws Exception {
        EnergyListing listing = new EnergyListing();
        listing.setId(1L);
        listing.setStatus(ListingStatus.CANCELLED);

        when(marketplaceService.cancelListing(anyLong(), anyLong())).thenReturn(listing);

        mockMvc.perform(post("/api/listings/1/cancel").param("prosumerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void cancelListingWhenUnavailableReturnsConflict() throws Exception {
        when(marketplaceService.cancelListing(anyLong(), anyLong()))
                .thenThrow(new ListingUnavailableException("Listing already cancelled"));

        mockMvc.perform(post("/api/listings/1/cancel").param("prosumerId", "1"))
                .andExpect(status().isConflict());
    }
}
