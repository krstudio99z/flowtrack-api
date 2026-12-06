package com.krs.flowtrack.flowtrack_api.dto;

import java.time.LocalDate;

public record GoalDelayImpact(
        Long goalId,
        String purpose,
        long daysDelayed,
        LocalDate projectedCompletionDate
) {
}
