package com.biddutpao.biddutpao.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.biddutpao.biddutpao.domain.NodeTelemetry;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.repository.NodeTelemetryRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class TelemetryServiceTest {

    @Autowired
    private TelemetryService telemetryService;
    @Autowired
    private NodeTelemetryRepository telemetryRepository;

    @Test
    void getLatestTelemetryReturnsMostRecentReading() {
        telemetryRepository.save(telemetry(Instant.now().minusSeconds(60), new BigDecimal("229.5")));
        telemetryRepository.save(telemetry(Instant.now(), new BigDecimal("231.2")));

        NodeTelemetry latest = telemetryService.getLatestTelemetry("BP-4821");

        assertThat(latest.getBusVoltage()).isEqualByComparingTo("231.2");
    }

    @Test
    void getLatestTelemetryThrowsForUnknownNode() {
        assertThatThrownBy(() -> telemetryService.getLatestTelemetry("BP-NOPE"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private NodeTelemetry telemetry(Instant timestamp, BigDecimal voltage) {
        NodeTelemetry telemetry = new NodeTelemetry();
        telemetry.setNodeId("BP-4821");
        telemetry.setBusVoltage(voltage);
        telemetry.setRecordedAt(timestamp);
        return telemetry;
    }
}
