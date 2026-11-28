package com.biddutpao.biddutpao.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PurchaseRequest(
        @NotNull Long listingId,
        @NotNull @Positive BigDecimal requestedKwh) {
}
