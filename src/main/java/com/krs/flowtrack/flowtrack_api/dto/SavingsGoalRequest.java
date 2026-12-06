package com.krs.flowtrack.flowtrack_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingsGoalRequest(
        @NotBlank @Size(max = 150) String purpose,
        @NotNull @DecimalMin(value = "0.01") BigDecimal targetAmount,
        @NotNull @DecimalMin("0.0") BigDecimal currentAmount,
        @NotNull LocalDate targetDate,
        Boolean active
) {
}
