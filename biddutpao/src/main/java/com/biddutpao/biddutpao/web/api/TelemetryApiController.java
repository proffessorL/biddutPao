package com.biddutpao.biddutpao.web.api;

import com.biddutpao.biddutpao.domain.NodeTelemetry;
import com.biddutpao.biddutpao.service.TelemetryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryApiController {

    private final TelemetryService telemetryService;

    public TelemetryApiController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @GetMapping("/{nodeId}")
    public ResponseEntity<NodeTelemetry> getLatestTelemetry(@PathVariable String nodeId) {
        return ResponseEntity.ok(telemetryService.getLatestTelemetry(nodeId));
    }
}
