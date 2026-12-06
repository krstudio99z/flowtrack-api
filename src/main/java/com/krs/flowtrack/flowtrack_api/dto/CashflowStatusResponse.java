package com.krs.flowtrack.flowtrack_api.dto;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record CashflowStatusResponse(
        YearMonth month,
        BigDecimal totalEarnedIncome,
        BigDecimal currentMonthExpenses,
        BigDecimal availableBalance,
        CashflowPressure pressure,
        BigDecimal averageHourlyIncome,
        List<ExpenseHourEquivalent> expenses
) {
}
