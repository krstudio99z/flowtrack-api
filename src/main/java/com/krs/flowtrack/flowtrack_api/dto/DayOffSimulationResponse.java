package com.krs.flowtrack.flowtrack_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DayOffSimulationResponse(
        LocalDate date,
        BigDecimal lostWages,
        BigDecimal estimatedActivityCost,
        BigDecimal totalFinancialImpact,
        List<GoalDelayImpact> goals
) {
}
