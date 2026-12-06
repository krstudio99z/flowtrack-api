package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record WorkShiftResponse(
        Long id,
        Long jobId,
        String jobName,
        LocalDate shiftDate,
        LocalTime startTime,
        LocalTime endTime,
        ShiftStatus status,
        BigDecimal hoursWorked,
        BigDecimal tips,
        BigDecimal allowance,
        BigDecimal expectedIncome,
        BigDecimal actualIncome,
        boolean nightShift,
        boolean holidayShift,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static WorkShiftResponse from(WorkShift shift) {
        return new WorkShiftResponse(
                shift.getId(),
                shift.getJob().getId(),
                shift.getJob().getName(),
                shift.getShiftDate(),
                shift.getStartTime(),
                shift.getEndTime(),
                shift.getStatus(),
                shift.getHoursWorked(),
                shift.getTips(),
                shift.getAllowance(),
                shift.getExpectedIncome(),
                shift.getActualIncome(),
                shift.isNightShift(),
                shift.isHolidayShift(),
                shift.getNotes(),
                shift.getCreatedAt(),
                shift.getUpdatedAt());
    }
}
