package com.biddutpao.biddutpao.web.dto;

import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.TradeStatus;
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
