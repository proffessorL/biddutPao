package com.biddutpao.domain.entity;

import com.biddutpao.domain.enums.TradeStatus;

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

@Entity
@Table(name = "trade")
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trade_code", nullable = false, unique = true, length = 40)
    private String tradeCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Prosumer buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private Prosumer seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id")
    private EnergyListing listing;

    @Column(name = "quantity_kwh", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityKwh;

    @Column(name = "unit_tariff", nullable = false, precision = 12, scale = 4)
    private BigDecimal unitTariff;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TradeStatus status = TradeStatus.ESCROW_LOCKED;

    @Column(name = "transaction_hash", length = 128)
    private String transactionHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "settled_at")
    private Instant settledAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTradeCode() {
        return tradeCode;
    }

    public void setTradeCode(String tradeCode) {
        this.tradeCode = tradeCode;
    }

    @JsonIgnore
    public Prosumer getBuyer() {
        return buyer;
    }

    public void setBuyer(Prosumer buyer) {
        this.buyer = buyer;
    }

    @JsonIgnore
    public Prosumer getSeller() {
        return seller;
    }

    public void setSeller(Prosumer seller) {
        this.seller = seller;
    }

    @JsonIgnore
    public EnergyListing getListing() {
        return listing;
    }

    public void setListing(EnergyListing listing) {
        this.listing = listing;
    }

    public BigDecimal getQuantityKwh() {
        return quantityKwh;
    }

    public void setQuantityKwh(BigDecimal quantityKwh) {
        this.quantityKwh = quantityKwh;
    }

    public BigDecimal getUnitTariff() {
        return unitTariff;
    }

    public void setUnitTariff(BigDecimal unitTariff) {
        this.unitTariff = unitTariff;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public TradeStatus getStatus() {
        return status;
    }

    public void setStatus(TradeStatus status) {
        this.status = status;
    }

    public String getTransactionHash() {
        return transactionHash;
    }

    public void setTransactionHash(String transactionHash) {
        this.transactionHash = transactionHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getSettledAt() {
        return settledAt;
    }

    public void setSettledAt(Instant settledAt) {
        this.settledAt = settledAt;
    }
}
