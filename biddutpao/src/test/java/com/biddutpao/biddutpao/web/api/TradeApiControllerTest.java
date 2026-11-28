package com.biddutpao.biddutpao.web.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.exception.InsufficientBalanceException;
import com.biddutpao.biddutpao.exception.ListingUnavailableException;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.service.TradeService;
import com.biddutpao.biddutpao.web.dto.TradeReceiptDto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TradeApiController.class)
@AutoConfigureMockMvc(addFilters = false)
class TradeApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TradeService tradeService;

    @Test
    void buyReturnsCreatedTrade() throws Exception {
        Trade trade = new Trade();
        trade.setId(1L);
        trade.setTradeCode("TRD-8821");
        trade.setQuantityKwh(new BigDecimal("5"));
        trade.setUnitTariff(new BigDecimal("10"));
        trade.setTotalAmount(new BigDecimal("50"));
        trade.setStatus(TradeStatus.ESCROW_LOCKED);
        trade.setTransactionHash("abc123");

        when(tradeService.executePurchase(anyLong(), anyLong(), any(BigDecimal.class)))
                .thenReturn(trade);

        mockMvc.perform(post("/api/trades/buy")
                        .param("buyerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listingId\":1,\"requestedKwh\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tradeCode").value("TRD-8821"))
                .andExpect(jsonPath("$.status").value("ESCROW_LOCKED"))
                .andExpect(jsonPath("$.totalAmount").value(50));
    }

    @Test
    void buyWithInsufficientBalanceReturnsBadRequest() throws Exception {
        when(tradeService.executePurchase(anyLong(), anyLong(), any(BigDecimal.class)))
                .thenThrow(new InsufficientBalanceException("Insufficient balance"));

        mockMvc.perform(post("/api/trades/buy")
                        .param("buyerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listingId\":1,\"requestedKwh\":100}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buyWithUnavailableListingReturnsConflict() throws Exception {
        when(tradeService.executePurchase(anyLong(), anyLong(), any(BigDecimal.class)))
                .thenThrow(new ListingUnavailableException("Listing not active"));

        mockMvc.perform(post("/api/trades/buy")
                        .param("buyerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listingId\":999,\"requestedKwh\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void buyWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/trades/buy")
                        .param("buyerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"listingId\":null,\"requestedKwh\":-5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getActiveTradesReturnsList() throws Exception {
        Trade trade = new Trade();
        trade.setId(1L);
        trade.setStatus(TradeStatus.ESCROW_LOCKED);

        when(tradeService.getActiveTrades()).thenReturn(List.of(trade));

        mockMvc.perform(get("/api/trades/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("ESCROW_LOCKED"));
    }

    @Test
    void getReceiptReturnsTradeReceipt() throws Exception {
        TradeReceiptDto receipt = new TradeReceiptDto(
                "TRD-8821", "Buyer One", "Seller One", EnergySource.SOLAR_PV,
                new BigDecimal("5"), new BigDecimal("10"), new BigDecimal("50"),
                TradeStatus.ESCROW_LOCKED, "hash123", Instant.now(), null);

        when(tradeService.getTradeReceipt(1L)).thenReturn(receipt);

        mockMvc.perform(get("/api/trades/1/receipt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tradeCode").value("TRD-8821"))
                .andExpect(jsonPath("$.buyerName").value("Buyer One"))
                .andExpect(jsonPath("$.sellerName").value("Seller One"))
                .andExpect(jsonPath("$.totalAmount").value(50));
    }

    @Test
    void getReceiptNotFoundReturns404() throws Exception {
        when(tradeService.getTradeReceipt(999L))
                .thenThrow(new ResourceNotFoundException("Trade not found: 999"));

        mockMvc.perform(get("/api/trades/999/receipt"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getReceiptByTradeCodeReturnsTradeReceipt() throws Exception {
        TradeReceiptDto receipt = new TradeReceiptDto(
                "TRD-8821", "Buyer One", "Seller One", EnergySource.SOLAR_PV,
                new BigDecimal("5"), new BigDecimal("10"), new BigDecimal("50"),
                TradeStatus.COMPLETED, "hash123", Instant.now(), Instant.now());

        when(tradeService.getTradeReceiptByCode("TRD-8821")).thenReturn(receipt);

        mockMvc.perform(get("/api/trades/TRD-8821/receipt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tradeCode").value("TRD-8821"))
                .andExpect(jsonPath("$.buyerName").value("Buyer One"))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.settledAt").exists());
    }
}
