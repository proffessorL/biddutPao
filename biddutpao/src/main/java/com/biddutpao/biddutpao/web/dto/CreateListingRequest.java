package com.biddutpao.biddutpao.web.dto;

import com.biddutpao.biddutpao.domain.EnergySource;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalTime;

public record CreateListingRequest(
        @NotNull EnergySource source,
        @NotNull @Positive BigDecimal totalKwh,
        @NotNull @Positive BigDecimal unitTariff,
        LocalTime startTime,
        LocalTime endTime) {

    @AssertTrue(message = "Listing start time must be before end time")
    public boolean isTimeWindowValid() {
        return startTime == null || endTime == null || !startTime.isAfter(endTime);
    }
}
