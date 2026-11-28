package com.biddutpao.biddutpao.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "node_telemetry")
public class NodeTelemetry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "node_id", nullable = false, length = 40)
    private String nodeId;

    @Column(name = "bus_voltage", precision = 12, scale = 3)
    private BigDecimal busVoltage;

    @Column(name = "current_amps", precision = 12, scale = 3)
    private BigDecimal currentAmps;

    @Column(name = "active_kw", precision = 12, scale = 3)
    private BigDecimal activeKw;

    @Column(name = "grid_frequency", precision = 12, scale = 3)
    private BigDecimal gridFrequency;

    @Column(name = "sync_percent", precision = 12, scale = 3)
    private BigDecimal syncPercent;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private Instant recordedAt = Instant.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public BigDecimal getBusVoltage() {
        return busVoltage;
    }

    public void setBusVoltage(BigDecimal busVoltage) {
        this.busVoltage = busVoltage;
    }

    public BigDecimal getCurrentAmps() {
        return currentAmps;
    }

    public void setCurrentAmps(BigDecimal currentAmps) {
        this.currentAmps = currentAmps;
    }

    public BigDecimal getActiveKw() {
        return activeKw;
    }

    public void setActiveKw(BigDecimal activeKw) {
        this.activeKw = activeKw;
    }

    public BigDecimal getGridFrequency() {
        return gridFrequency;
    }

    public void setGridFrequency(BigDecimal gridFrequency) {
        this.gridFrequency = gridFrequency;
    }

    public BigDecimal getSyncPercent() {
        return syncPercent;
    }

    public void setSyncPercent(BigDecimal syncPercent) {
        this.syncPercent = syncPercent;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }
}
