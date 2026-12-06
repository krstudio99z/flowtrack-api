package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.ExpenseRequest;
import com.krs.flowtrack.flowtrack_api.dto.ExpenseResponse;
import com.krs.flowtrack.flowtrack_api.entity.Expense;
import com.krs.flowtrack.flowtrack_api.repository.ExpenseRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Comparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final SavingsGoalService savingsGoalService;

    public ExpenseService(ExpenseRepository expenseRepository, SavingsGoalService savingsGoalService) {
        this.expenseRepository = expenseRepository;
        this.savingsGoalService = savingsGoalService;
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> findAll() {
        return expenseRepository.findAll().stream()
                .sorted(Comparator.comparing(Expense::getExpenseDate).reversed())
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse findById(Long id) {
        return ExpenseResponse.from(getExpense(id));
    }

    public ExpenseResponse create(ExpenseRequest request) {
        Expense expense = new Expense();
        apply(expense, request);
        Expense saved = expenseRepository.save(expense);
        savingsGoalService.recalculateActiveGoals();
        return ExpenseResponse.from(saved);
    }

    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = getExpense(id);
        apply(expense, request);
        Expense saved = expenseRepository.save(expense);
        savingsGoalService.recalculateActiveGoals();
        return ExpenseResponse.from(saved);
    }

    public void delete(Long id) {
        expenseRepository.delete(getExpense(id));
        savingsGoalService.recalculateActiveGoals();
    }

    private Expense getExpense(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expense " + id + " was not found"));
    }

    private void apply(Expense expense, ExpenseRequest request) {
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setExpenseDate(request.expenseDate());
        expense.setDescription(request.description());
    }
}
