package com.biddutpao.biddutpao.web.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.biddutpao.biddutpao.domain.NodeTelemetry;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.service.TelemetryService;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TelemetryApiController.class)
@AutoConfigureMockMvc(addFilters = false)
class TelemetryApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TelemetryService telemetryService;

    @Test
    void getLatestTelemetryReturnsReading() throws Exception {
        NodeTelemetry telemetry = new NodeTelemetry();
        telemetry.setNodeId("BP-4821");
        telemetry.setBusVoltage(new BigDecimal("230.4"));
        telemetry.setCurrentAmps(new BigDecimal("13.9"));
        telemetry.setActiveKw(new BigDecimal("3.2"));
        telemetry.setGridFrequency(new BigDecimal("50.02"));
        telemetry.setSyncPercent(new BigDecimal("99.8"));
        telemetry.setRecordedAt(Instant.now());

        when(telemetryService.getLatestTelemetry("BP-4821")).thenReturn(telemetry);

        mockMvc.perform(get("/api/telemetry/BP-4821"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodeId").value("BP-4821"))
                .andExpect(jsonPath("$.busVoltage").value(230.4))
                .andExpect(jsonPath("$.gridFrequency").value(50.02));
    }

    @Test
    void getLatestTelemetryForUnknownNodeReturns404() throws Exception {
        when(telemetryService.getLatestTelemetry("BP-NOPE"))
                .thenThrow(new ResourceNotFoundException("No telemetry for node BP-NOPE"));

        mockMvc.perform(get("/api/telemetry/BP-NOPE"))
                .andExpect(status().isNotFound());
    }
}
