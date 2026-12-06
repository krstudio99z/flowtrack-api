package com.krs.flowtrack.flowtrack_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.krs.flowtrack.flowtrack_api.dto.CashflowPressure;
import com.krs.flowtrack.flowtrack_api.dto.CashflowStatusResponse;
import com.krs.flowtrack.flowtrack_api.dto.MonthlyCompareResponse;
import com.krs.flowtrack.flowtrack_api.dto.SavingsGoalRequest;
import com.krs.flowtrack.flowtrack_api.dto.SavingsGoalResponse;
import com.krs.flowtrack.flowtrack_api.entity.Expense;
import com.krs.flowtrack.flowtrack_api.entity.Expense.ExpenseCategory;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.repository.ExpenseRepository;
import com.krs.flowtrack.flowtrack_api.repository.SavingsGoalRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class FinancialServicesTest {

    @Test
    void cashflowStatusUsesCompletedIncomeAndConvertsExpensesToHours() {
        YearMonth month = YearMonth.now();
        FinancialMetricsService metrics = mock(FinancialMetricsService.class);
        when(metrics.calculate(month)).thenReturn(new MonthlyFinancials(
                new BigDecimal("1000.00"),
                new BigDecimal("750.00"),
                new BigDecimal("50.00"),
                new BigDecimal("25.00")));

        Expense expense = new Expense();
        expense.setId(3L);
        expense.setAmount(new BigDecimal("125.00"));
        expense.setCategory(ExpenseCategory.FOOD);
        expense.setExpenseDate(month.atDay(3));
        ExpenseRepository expenses = mock(ExpenseRepository.class);
        when(expenses.findAllByExpenseDateBetweenOrderByExpenseDateDesc(
                month.atDay(1), month.atEndOfMonth()))
                .thenReturn(List.of(expense));

        CashflowStatusResponse result = new CashflowService(metrics, expenses).getCurrentStatus();

        assertEquals(CashflowPressure.WARNING, result.pressure());
        assertEquals(new BigDecimal("250.00"), result.availableBalance());
        assertEquals(new BigDecimal("20.00"), result.averageHourlyIncome());
        assertEquals(new BigDecimal("6.25"), result.expenses().get(0).workHoursEquivalent());
    }

    @Test
    void monthlyReportReturnsPercentageChangesAndSavingsRatePoints() {
        FinancialMetricsService metrics = mock(FinancialMetricsService.class);
        YearMonth currentMonth = YearMonth.of(2026, 3);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        when(metrics.calculate(currentMonth)).thenReturn(new MonthlyFinancials(
                new BigDecimal("1200.00"), new BigDecimal("600.00"),
                new BigDecimal("30.00"), new BigDecimal("50.00")));
        when(metrics.calculate(previousMonth)).thenReturn(new MonthlyFinancials(
                new BigDecimal("1000.00"), new BigDecimal("500.00"),
                new BigDecimal("25.00"), new BigDecimal("50.00")));

        MonthlyCompareResponse result = new MonthlyReportService(metrics).compare(3, 2026);

        assertEquals(new BigDecimal("20.00"), result.income().percentageChange());
        assertEquals(new BigDecimal("20.00"), result.expenses().percentageChange());
        assertEquals(new BigDecimal("20.00"), result.workHours().percentageChange());
        assertEquals(new BigDecimal("0.00"), result.savingsRate().changePercentagePoints());
    }

    @Test
    void activeGoalProjectionUsesTrailingThirtyDaySurplus() {
        LocalDate today = LocalDate.now();
        WorkShift completedShift = new WorkShift();
        completedShift.setActualIncome(new BigDecimal("300.00"));
        WorkShiftRepository shifts = mock(WorkShiftRepository.class);
        when(shifts.findAllByStatusAndShiftDateBetween(
                ShiftStatus.COMPLETED, today.minusDays(29), today))
                .thenReturn(List.of(completedShift));
        ExpenseRepository expenses = mock(ExpenseRepository.class);
        when(expenses.findAllByExpenseDateBetween(today.minusDays(29), today))
                .thenReturn(List.of());
        SavingsGoalRepository goals = mock(SavingsGoalRepository.class);
        when(goals.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        SavingsGoalResponse result = new SavingsGoalService(goals, shifts, expenses).create(
                new SavingsGoalRequest(
                        "Tuition",
                        new BigDecimal("1000.00"),
                        new BigDecimal("500.00"),
                        today.plusDays(60),
                        true));

        assertEquals(new BigDecimal("50.00"), result.progressPercentage());
        assertEquals(today.plusDays(50), result.projectedCompletionDate());
        assertEquals(0, result.delayDays());
    }

    @Test
    void zeroPreviousValueHasUndefinedPercentageChange() {
        FinancialMetricsService metrics = mock(FinancialMetricsService.class);
        YearMonth current = YearMonth.of(2026, 4);
        MonthlyFinancials thisMonth = new MonthlyFinancials(
                new BigDecimal("100.00"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("100.00"));
        MonthlyFinancials lastMonth = new MonthlyFinancials(
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
        when(metrics.calculate(current)).thenReturn(thisMonth);
        when(metrics.calculate(current.minusMonths(1))).thenReturn(lastMonth);

        assertNull(new MonthlyReportService(metrics).compare(4, 2026).income().percentageChange());
    }
}
