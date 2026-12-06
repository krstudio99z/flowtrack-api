package com.krs.flowtrack.flowtrack_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record JobRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 120) String employer,
        @DecimalMin("0.0") BigDecimal hourlyRate,
        @DecimalMin(value = "0.0", inclusive = false) BigDecimal nightMultiplier,
        @DecimalMin(value = "0.0", inclusive = false) BigDecimal holidayMultiplier,
        @DecimalMin("0.0") BigDecimal fixedShiftPay,
        @DecimalMin("0.0") BigDecimal defaultAllowance,
        Boolean active
) {
}
