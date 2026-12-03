package com.biddutpao.dto;

import com.biddutpao.domain.enums.EnergySource;
import com.biddutpao.domain.enums.TradeStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record TradeReceiptDto(
        String tradeCode,
        String buyerName,
        String sellerName,
        EnergySource source,
        BigDecimal quantityKwh,
        BigDecimal unitTariff,
        BigDecimal totalAmount,
        TradeStatus status,
        String transactionHash,
        Instant createdAt,
        Instant settledAt) {
}
