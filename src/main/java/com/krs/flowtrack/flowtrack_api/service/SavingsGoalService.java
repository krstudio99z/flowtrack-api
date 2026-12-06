package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.SavingsGoalRequest;
import com.krs.flowtrack.flowtrack_api.dto.SavingsGoalResponse;
import com.krs.flowtrack.flowtrack_api.entity.SavingsGoal;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.repository.ExpenseRepository;
import com.krs.flowtrack.flowtrack_api.repository.SavingsGoalRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SavingsGoalService {

    private static final long SURPLUS_LOOKBACK_DAYS = 30;

    private final SavingsGoalRepository savingsGoalRepository;
    private final WorkShiftRepository workShiftRepository;
    private final ExpenseRepository expenseRepository;

    public SavingsGoalService(
            SavingsGoalRepository savingsGoalRepository,
            WorkShiftRepository workShiftRepository,
            ExpenseRepository expenseRepository) {
        this.savingsGoalRepository = savingsGoalRepository;
        this.workShiftRepository = workShiftRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<SavingsGoalResponse> findAll() {
        recalculateActiveGoals();
        return savingsGoalRepository.findAll().stream()
                .map(SavingsGoalResponse::from)
                .toList();
    }

    public SavingsGoalResponse findById(Long id) {
        SavingsGoal goal = getGoal(id);
        if (goal.isActive()) {
            updateProjection(goal, dailySurplus(LocalDate.now()), LocalDate.now());
            goal = savingsGoalRepository.save(goal);
        }
        return SavingsGoalResponse.from(goal);
    }

    public SavingsGoalResponse create(SavingsGoalRequest request) {
        SavingsGoal goal = new SavingsGoal();
        apply(goal, request);
        goal.setActive(request.active() == null || request.active());
        updateProjection(goal, dailySurplus(LocalDate.now()), LocalDate.now());
        return SavingsGoalResponse.from(savingsGoalRepository.save(goal));
    }

    public SavingsGoalResponse update(Long id, SavingsGoalRequest request) {
        SavingsGoal goal = getGoal(id);
        apply(goal, request);
        if (request.active() != null) {
            goal.setActive(request.active());
        }
        if (goal.isActive()) {
            updateProjection(goal, dailySurplus(LocalDate.now()), LocalDate.now());
        } else {
            goal.setProjectedCompletionDate(null);
            goal.setDelayDays(0);
        }
        return SavingsGoalResponse.from(savingsGoalRepository.save(goal));
    }

    public void delete(Long id) {
        savingsGoalRepository.delete(getGoal(id));
    }

    public void recalculateActiveGoals() {
        List<SavingsGoal> activeGoals = savingsGoalRepository.findAllByActiveTrue();
        if (activeGoals.isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        BigDecimal dailySurplus = dailySurplus(today);
        activeGoals.forEach(goal -> updateProjection(goal, dailySurplus, today));
        savingsGoalRepository.saveAll(activeGoals);
    }

    private BigDecimal dailySurplus(LocalDate today) {
        LocalDate from = today.minusDays(SURPLUS_LOOKBACK_DAYS - 1);
        BigDecimal earned = workShiftRepository.findAllByStatusAndShiftDateBetween(
                        ShiftStatus.COMPLETED, from, today)
                .stream()
                .map(WorkShift::getActualIncome)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spending = expenseRepository.findAllByExpenseDateBetween(from, today).stream()
                .map(expense -> expense.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return earned.subtract(spending)
                .divide(BigDecimal.valueOf(SURPLUS_LOOKBACK_DAYS), 8, RoundingMode.HALF_UP);
    }

    private void updateProjection(SavingsGoal goal, BigDecimal dailySurplus, LocalDate today) {
        BigDecimal remaining = goal.getTargetAmount().subtract(goal.getCurrentAmount()).max(BigDecimal.ZERO);
        if (remaining.signum() == 0) {
            goal.setProjectedCompletionDate(today);
            goal.setDelayDays((int) Math.min(
                    Integer.MAX_VALUE,
                    Math.max(0, ChronoUnit.DAYS.between(goal.getTargetDate(), today))));
            return;
        }
        if (dailySurplus.signum() <= 0) {
            goal.setProjectedCompletionDate(null);
            goal.setDelayDays(0);
            return;
        }

        long daysToCompletion = remaining.divide(dailySurplus, 0, RoundingMode.CEILING).longValue();
        LocalDate projectedDate = today.plusDays(daysToCompletion);
        long delay = Math.max(0, ChronoUnit.DAYS.between(goal.getTargetDate(), projectedDate));
        goal.setProjectedCompletionDate(projectedDate);
        goal.setDelayDays((int) Math.min(Integer.MAX_VALUE, delay));
    }

    private void apply(SavingsGoal goal, SavingsGoalRequest request) {
        goal.setPurpose(request.purpose().trim());
        goal.setTargetAmount(request.targetAmount());
        goal.setCurrentAmount(request.currentAmount());
        goal.setTargetDate(request.targetDate());
    }

    private SavingsGoal getGoal(Long id) {
        return savingsGoalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Savings goal " + id + " was not found"));
    }
}
