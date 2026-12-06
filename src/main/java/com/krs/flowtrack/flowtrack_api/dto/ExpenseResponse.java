package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.Expense;
import com.krs.flowtrack.flowtrack_api.entity.Expense.ExpenseCategory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpenseResponse(
        Long id,
        BigDecimal amount,
        ExpenseCategory category,
        LocalDate expenseDate,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getExpenseDate(),
                expense.getDescription(),
                expense.getCreatedAt(),
                expense.getUpdatedAt());
    }
}
