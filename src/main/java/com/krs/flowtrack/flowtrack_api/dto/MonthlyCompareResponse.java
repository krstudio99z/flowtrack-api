package com.krs.flowtrack.flowtrack_api.dto;

import java.time.YearMonth;

public record MonthlyCompareResponse(
        YearMonth month,
        YearMonth previousMonth,
        MonthlyMetricComparison income,
        MonthlyMetricComparison expenses,
        MonthlyMetricComparison workHours,
        SavingsRateComparison savingsRate
) {
}
