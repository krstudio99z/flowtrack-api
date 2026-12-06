package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record WorkShiftRequest(
        @NotNull Long jobId,
        @NotNull LocalDate shiftDate,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        ShiftStatus status,
        @DecimalMin("0.0") BigDecimal hoursWorked,
        @DecimalMin("0.0") BigDecimal tips,
        @DecimalMin("0.0") BigDecimal allowance,
        @DecimalMin("0.0") BigDecimal actualIncome,
        boolean nightShift,
        boolean holidayShift,
        @Size(max = 500) String notes
) {
}
