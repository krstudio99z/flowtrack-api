package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.MonthlyCompareResponse;
import com.krs.flowtrack.flowtrack_api.dto.MonthlyMetricComparison;
import com.krs.flowtrack.flowtrack_api.dto.SavingsRateComparison;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MonthlyReportService {

    private final FinancialMetricsService financialMetricsService;

    public MonthlyReportService(FinancialMetricsService financialMetricsService) {
        this.financialMetricsService = financialMetricsService;
    }

    public MonthlyCompareResponse compare(int month, int year) {
        if (month < 1 || month > 12 || year < 1 || year > 9999) {
            throw new IllegalArgumentException("month must be 1-12 and year must be 1-9999");
        }
        YearMonth currentMonth = YearMonth.of(year, month);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        MonthlyFinancials current = financialMetricsService.calculate(currentMonth);
        MonthlyFinancials previous = financialMetricsService.calculate(previousMonth);

        return new MonthlyCompareResponse(
                currentMonth,
                previousMonth,
                compareMetric(current.earnedIncome(), previous.earnedIncome()),
                compareMetric(current.expenses(), previous.expenses()),
                compareMetric(current.workHours(), previous.workHours()),
                compareSavingsRate(current.savingsRate(), previous.savingsRate()));
    }

    private MonthlyMetricComparison compareMetric(BigDecimal current, BigDecimal previous) {
        BigDecimal percentageChange = previous.signum() == 0
                ? (current.signum() == 0 ? BigDecimal.ZERO : null)
                : current.subtract(previous)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(previous.abs(), 2, RoundingMode.HALF_UP);
        return new MonthlyMetricComparison(current, previous, percentageChange);
    }

    private SavingsRateComparison compareSavingsRate(BigDecimal current, BigDecimal previous) {
        return new SavingsRateComparison(
                current,
                previous,
                current == null || previous == null ? null : current.subtract(previous).setScale(2, RoundingMode.HALF_UP));
    }
}
