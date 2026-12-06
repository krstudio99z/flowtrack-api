package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.Expense.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseHourEquivalent(
        Long expenseId,
        String description,
        ExpenseCategory category,
        LocalDate expenseDate,
        BigDecimal amount,
        BigDecimal workHoursEquivalent
) {
}
