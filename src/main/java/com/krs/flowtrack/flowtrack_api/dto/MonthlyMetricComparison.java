package com.krs.flowtrack.flowtrack_api.dto;

import java.math.BigDecimal;

public record MonthlyMetricComparison(
        BigDecimal current,
        BigDecimal previous,
        BigDecimal percentageChange
) {
}
