package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.CashflowPressure;
import com.krs.flowtrack.flowtrack_api.dto.CashflowStatusResponse;
import com.krs.flowtrack.flowtrack_api.dto.ExpenseHourEquivalent;
import com.krs.flowtrack.flowtrack_api.entity.Expense;
import com.krs.flowtrack.flowtrack_api.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CashflowService {

    private static final BigDecimal WARNING_RATIO = new BigDecimal("75");
    private final FinancialMetricsService financialMetricsService;
    private final ExpenseRepository expenseRepository;

    public CashflowService(
            FinancialMetricsService financialMetricsService,
            ExpenseRepository expenseRepository) {
        this.financialMetricsService = financialMetricsService;
        this.expenseRepository = expenseRepository;
    }

    public CashflowStatusResponse getCurrentStatus() {
        YearMonth currentMonth = YearMonth.now();
        MonthlyFinancials totals = financialMetricsService.calculate(currentMonth);
        BigDecimal availableBalance = totals.earnedIncome().subtract(totals.expenses())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal averageHourlyIncome = totals.workHours().signum() == 0
                ? null
                : totals.earnedIncome().divide(totals.workHours(), 2, RoundingMode.HALF_UP);

        List<ExpenseHourEquivalent> expenses = expenseRepository.findAllByExpenseDateBetweenOrderByExpenseDateDesc(
                        currentMonth.atDay(1), currentMonth.atEndOfMonth())
                .stream()
                .map(expense -> toHoursEquivalent(expense, averageHourlyIncome))
                .toList();

        return new CashflowStatusResponse(
                currentMonth,
                totals.earnedIncome(),
                totals.expenses(),
                availableBalance,
                pressure(totals.earnedIncome(), totals.expenses()),
                averageHourlyIncome,
                expenses);
    }

    private CashflowPressure pressure(BigDecimal income, BigDecimal expenses) {
        if (income.signum() <= 0) {
            return expenses.signum() > 0 ? CashflowPressure.DANGER : CashflowPressure.SAFE;
        }
        BigDecimal spendingRatio = expenses.multiply(BigDecimal.valueOf(100))
                .divide(income, 4, RoundingMode.HALF_UP);
        if (spendingRatio.compareTo(BigDecimal.valueOf(100)) >= 0) {
            return CashflowPressure.DANGER;
        }
        return spendingRatio.compareTo(WARNING_RATIO) >= 0
                ? CashflowPressure.WARNING
                : CashflowPressure.SAFE;
    }

    private ExpenseHourEquivalent toHoursEquivalent(Expense expense, BigDecimal averageHourlyIncome) {
        BigDecimal hours = averageHourlyIncome == null || averageHourlyIncome.signum() <= 0
                ? null
                : expense.getAmount().divide(averageHourlyIncome, 2, RoundingMode.HALF_UP);
        return new ExpenseHourEquivalent(
                expense.getId(),
                expense.getDescription(),
                expense.getCategory(),
                expense.getExpenseDate(),
                expense.getAmount(),
                hours);
    }
}
