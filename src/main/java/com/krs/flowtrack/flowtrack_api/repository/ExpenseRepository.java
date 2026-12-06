package com.krs.flowtrack.flowtrack_api.repository;

import com.krs.flowtrack.flowtrack_api.entity.Expense;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByExpenseDateBetweenOrderByExpenseDateDesc(LocalDate startDate, LocalDate endDate);

    List<Expense> findAllByExpenseDateBetween(LocalDate startDate, LocalDate endDate);
}
