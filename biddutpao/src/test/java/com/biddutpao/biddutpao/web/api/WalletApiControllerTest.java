package com.biddutpao.biddutpao.web.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.biddutpao.biddutpao.domain.LedgerEntry;
import com.biddutpao.biddutpao.domain.TransactionType;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.exception.InsufficientBalanceException;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.service.WalletService;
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

@WebMvcTest(WalletApiController.class)
@AutoConfigureMockMvc(addFilters = false)
class WalletApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WalletService walletService;

    @Test
    void topUpReturnsUpdatedWallet() throws Exception {
        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setAvailableBalance(new BigDecimal("1250.00"));

        when(walletService.topUp(anyLong(), any(BigDecimal.class), any(String.class)))
                .thenReturn(wallet);

        mockMvc.perform(post("/api/wallet/topup")
                        .param("prosumerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":250,\"paymentRail\":\"bKash\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableBalance").value(1250.00));
    }

    @Test
    void topUpWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/wallet/topup")
                        .param("prosumerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-100,\"paymentRail\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void withdrawReturnsUpdatedWallet() throws Exception {
        Wallet wallet = new Wallet();
        wallet.setId(1L);
        wallet.setAvailableBalance(new BigDecimal("700.00"));

        when(walletService.withdraw(anyLong(), any(BigDecimal.class))).thenReturn(wallet);

        mockMvc.perform(post("/api/wallet/withdraw")
                        .param("prosumerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":300}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableBalance").value(700.00));
    }

    @Test
    void withdrawWithInsufficientBalanceReturnsBadRequest() throws Exception {
        when(walletService.withdraw(anyLong(), any(BigDecimal.class)))
                .thenThrow(new InsufficientBalanceException("Insufficient balance"));

        mockMvc.perform(post("/api/wallet/withdraw")
                        .param("prosumerId", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":5000}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getLedgerReturnsEntries() throws Exception {
        Wallet wallet = new Wallet();
        wallet.setId(1L);
        LedgerEntry entry = new LedgerEntry(wallet, TransactionType.TOPUP,
                new BigDecimal("250"), "bKash", "Top-up via bKash");
        entry.setCreatedAt(Instant.now());

        when(walletService.getWallet(anyLong())).thenReturn(wallet);
        when(walletService.getLedger(anyLong())).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/wallet/ledger").param("prosumerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("TOPUP"))
                .andExpect(jsonPath("$[0].amount").value(250));
    }

    @Test
    void getLedgerWithUnknownProsumerReturns404() throws Exception {
        when(walletService.getWallet(anyLong()))
                .thenThrow(new ResourceNotFoundException("Wallet not found"));

        mockMvc.perform(get("/api/wallet/ledger").param("prosumerId", "999"))
                .andExpect(status().isNotFound());
    }
}
