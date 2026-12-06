package com.krs.flowtrack.flowtrack_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record DayOffSimulationRequest(
        @NotNull LocalDate date,
        @NotNull @DecimalMin("0.0") BigDecimal estimatedActivityCost
) {
}
