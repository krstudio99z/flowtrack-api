package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.repository.ExpenseRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FinancialMetricsService {

    private final WorkShiftRepository workShiftRepository;
    private final ExpenseRepository expenseRepository;

    public FinancialMetricsService(
            WorkShiftRepository workShiftRepository,
            ExpenseRepository expenseRepository) {
        this.workShiftRepository = workShiftRepository;
        this.expenseRepository = expenseRepository;
    }

    public MonthlyFinancials calculate(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        List<WorkShift> completedShifts = workShiftRepository.findAllByStatusAndShiftDateBetween(
                ShiftStatus.COMPLETED, start, end);

        BigDecimal earnedIncome = completedShifts.stream()
                .map(WorkShift::getActualIncome)
                .filter(value -> value != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal workHours = completedShifts.stream()
                .filter(shift -> shift.getActualIncome() != null)
                .map(FinancialMetricsService::hoursWorked)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expenses = expenseRepository.findAllByExpenseDateBetween(start, end).stream()
                .map(expense -> expense.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal savingsRate = earnedIncome.signum() == 0
                ? null
                : earnedIncome.subtract(expenses)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(earnedIncome, 2, RoundingMode.HALF_UP);

        return new MonthlyFinancials(
                money(earnedIncome),
                money(expenses),
                workHours.setScale(2, RoundingMode.HALF_UP),
                savingsRate);
    }

    static BigDecimal hoursWorked(WorkShift shift) {
        if (shift.getHoursWorked() != null) {
            return shift.getHoursWorked();
        }
        long minutes = Duration.between(shift.getStartTime(), shift.getEndTime()).toMinutes();
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
    }

    static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
