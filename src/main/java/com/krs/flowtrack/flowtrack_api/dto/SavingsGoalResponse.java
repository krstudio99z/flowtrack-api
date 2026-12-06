package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.SavingsGoal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SavingsGoalResponse(
        Long id,
        String purpose,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal progressPercentage,
        LocalDate targetDate,
        LocalDate projectedCompletionDate,
        Integer delayDays,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static SavingsGoalResponse from(SavingsGoal goal) {
        BigDecimal progress = goal.getTargetAmount().signum() == 0
                ? BigDecimal.ZERO
                : goal.getCurrentAmount()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(goal.getTargetAmount(), 2, java.math.RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100));
        return new SavingsGoalResponse(
                goal.getId(),
                goal.getPurpose(),
                goal.getTargetAmount(),
                goal.getCurrentAmount(),
                progress,
                goal.getTargetDate(),
                goal.getProjectedCompletionDate(),
                goal.getDelayDays(),
                goal.isActive(),
                goal.getCreatedAt(),
                goal.getUpdatedAt());
    }
}
