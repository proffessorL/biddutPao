package com.biddutpao.domain.entity;

import com.biddutpao.domain.enums.EnergySource;
import com.biddutpao.domain.enums.ListingStatus;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;

@Entity
@Table(name = "energy_listing")
public class EnergyListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Prosumer seller;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 30)
    private EnergySource source;

    @Column(name = "total_kwh", nullable = false, precision = 12, scale = 3)
    private BigDecimal totalKwh;

    @Column(name = "available_kwh", nullable = false, precision = 12, scale = 3)
    private BigDecimal availableKwh;

    @Column(name = "unit_tariff", nullable = false, precision = 12, scale = 4)
    private BigDecimal unitTariff;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ListingStatus status = ListingStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @JsonIgnore
    public Prosumer getSeller() {
        return seller;
    }

    public Long getSellerId() {
        return seller != null ? seller.getId() : null;
    }

    public void setSeller(Prosumer seller) {
        this.seller = seller;
    }

    public EnergySource getSource() {
        return source;
    }

    public void setSource(EnergySource source) {
        this.source = source;
    }

    public BigDecimal getTotalKwh() {
        return totalKwh;
    }

    public void setTotalKwh(BigDecimal totalKwh) {
        this.totalKwh = totalKwh;
    }

    public BigDecimal getAvailableKwh() {
        return availableKwh;
    }

    public void setAvailableKwh(BigDecimal availableKwh) {
        this.availableKwh = availableKwh;
    }

    public BigDecimal getUnitTariff() {
        return unitTariff;
    }

    public void setUnitTariff(BigDecimal unitTariff) {
        this.unitTariff = unitTariff;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public void setStatus(ListingStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
