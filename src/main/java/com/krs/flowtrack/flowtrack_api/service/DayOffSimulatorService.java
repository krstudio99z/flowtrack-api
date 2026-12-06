package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.DayOffSimulationRequest;
import com.krs.flowtrack.flowtrack_api.dto.DayOffSimulationResponse;
import com.krs.flowtrack.flowtrack_api.dto.GoalDelayImpact;
import com.krs.flowtrack.flowtrack_api.entity.SavingsGoal;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.repository.SavingsGoalRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DayOffSimulatorService {

    private final WorkShiftRepository workShiftRepository;
    private final SavingsGoalRepository savingsGoalRepository;
    private final WorkShiftService workShiftService;

    public DayOffSimulatorService(
            WorkShiftRepository workShiftRepository,
            SavingsGoalRepository savingsGoalRepository,
            WorkShiftService workShiftService) {
        this.workShiftRepository = workShiftRepository;
        this.savingsGoalRepository = savingsGoalRepository;
        this.workShiftService = workShiftService;
    }

    public DayOffSimulationResponse simulate(DayOffSimulationRequest request) {
        BigDecimal lostWages = workShiftRepository.findAllByShiftDate(request.date()).stream()
                .filter(shift -> shift.getStatus() == ShiftStatus.PLANNED)
                .map(workShiftService::estimateExpectedIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalImpact = lostWages.add(request.estimatedActivityCost())
                .setScale(2, RoundingMode.HALF_UP);
        List<GoalDelayImpact> goalImpacts = savingsGoalRepository.findAllByActiveTrue().stream()
                .map(goal -> calculateGoalDelay(goal, request, totalImpact))
                .toList();

        return new DayOffSimulationResponse(
                request.date(),
                lostWages,
                request.estimatedActivityCost().setScale(2, RoundingMode.HALF_UP),
                totalImpact,
                goalImpacts);
    }

    private GoalDelayImpact calculateGoalDelay(
            SavingsGoal goal,
            DayOffSimulationRequest request,
            BigDecimal financialImpact) {
        BigDecimal remaining = goal.getTargetAmount().subtract(goal.getCurrentAmount()).max(BigDecimal.ZERO);
        long additionalDelayDays = 0;
        if (financialImpact.signum() > 0 && remaining.signum() > 0) {
            long daysUntilTarget = Math.max(1, ChronoUnit.DAYS.between(request.date(), goal.getTargetDate()));
            BigDecimal dailySavingTarget = remaining.divide(
                    BigDecimal.valueOf(daysUntilTarget), MathContext.DECIMAL128);
            additionalDelayDays = financialImpact.divide(dailySavingTarget, 0, RoundingMode.CEILING).longValue();
        }

        long existingDelayDays = goal.getDelayDays() == null ? 0 : goal.getDelayDays();
        long projectedDelayDays = Math.addExact(existingDelayDays, additionalDelayDays);
        return new GoalDelayImpact(
                goal.getId(),
                goal.getPurpose(),
                projectedDelayDays,
                goal.getTargetDate().plusDays(projectedDelayDays));
    }
}
