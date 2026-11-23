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
@Table(name = "prosumer")
public class Prosumer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", length = 160)
    private String email;

    @Column(name = "node_id", length = 40)
    private String nodeId;

    @Column(name = "grid_node", length = 120)
    private String gridNode;

    @Column(name = "feeder_line", length = 120)
    private String feederLine;

    @Column(name = "solar_capacity_kw", precision = 12, scale = 3)
    private BigDecimal solarCapacityKw;

    @Column(name = "battery_capacity_kwh", precision = 12, scale = 3)
    private BigDecimal batteryCapacityKwh;

    @Column(name = "current_surplus_kwh", precision = 12, scale = 3)
    private BigDecimal currentSurplusKwh;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getGridNode() {
        return gridNode;
    }

    public void setGridNode(String gridNode) {
        this.gridNode = gridNode;
    }

    public String getFeederLine() {
        return feederLine;
    }

    public void setFeederLine(String feederLine) {
        this.feederLine = feederLine;
    }

    public BigDecimal getSolarCapacityKw() {
        return solarCapacityKw;
    }

    public void setSolarCapacityKw(BigDecimal solarCapacityKw) {
        this.solarCapacityKw = solarCapacityKw;
    }

    public BigDecimal getBatteryCapacityKwh() {
        return batteryCapacityKwh;
    }

    public void setBatteryCapacityKwh(BigDecimal batteryCapacityKwh) {
        this.batteryCapacityKwh = batteryCapacityKwh;
    }

    public BigDecimal getCurrentSurplusKwh() {
        return currentSurplusKwh;
    }

    public void setCurrentSurplusKwh(BigDecimal currentSurplusKwh) {
        this.currentSurplusKwh = currentSurplusKwh;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
