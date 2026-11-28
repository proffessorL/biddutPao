package com.biddutpao.biddutpao.service;

import com.biddutpao.biddutpao.domain.NodeTelemetry;
import com.biddutpao.biddutpao.exception.ResourceNotFoundException;
import com.biddutpao.biddutpao.repository.NodeTelemetryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TelemetryService {

    private final NodeTelemetryRepository telemetryRepository;

    public TelemetryService(NodeTelemetryRepository telemetryRepository) {
        this.telemetryRepository = telemetryRepository;
    }

    @Transactional(readOnly = true)
    public NodeTelemetry getLatestTelemetry(String nodeId) {
        return telemetryRepository.findTopByNodeIdOrderByRecordedAtDesc(nodeId)
                .orElseThrow(() -> new ResourceNotFoundException("No telemetry for node " + nodeId));
    }
}
