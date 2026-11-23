package com.biddutpao.biddutpao.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record TopupRequest(
        @NotNull @Positive BigDecimal amount,
        @NotBlank String paymentRail) {
}
