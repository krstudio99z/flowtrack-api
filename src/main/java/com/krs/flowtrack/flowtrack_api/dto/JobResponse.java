package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.Job;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record JobResponse(
        Long id,
        String name,
        String employer,
        BigDecimal hourlyRate,
        BigDecimal nightMultiplier,
        BigDecimal holidayMultiplier,
        BigDecimal fixedShiftPay,
        BigDecimal defaultAllowance,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static JobResponse from(Job job) {
        return new JobResponse(
                job.getId(),
                job.getName(),
                job.getEmployer(),
                job.getHourlyRate(),
                job.getNightMultiplier(),
                job.getHolidayMultiplier(),
                job.getFixedShiftPay(),
                job.getDefaultAllowance(),
                job.isActive(),
                job.getCreatedAt(),
                job.getUpdatedAt());
    }
}
