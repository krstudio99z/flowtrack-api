package com.krs.flowtrack.flowtrack_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.krs.flowtrack.flowtrack_api.dto.DayOffSimulationRequest;
import com.krs.flowtrack.flowtrack_api.dto.DayOffSimulationResponse;
import com.krs.flowtrack.flowtrack_api.entity.Job;
import com.krs.flowtrack.flowtrack_api.entity.SavingsGoal;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.repository.JobRepository;
import com.krs.flowtrack.flowtrack_api.repository.SavingsGoalRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DayOffSimulatorServiceTest {

    @Test
    void totalsPlannedShiftPayActivityCostAndGoalDelay() {
        LocalDate dayOff = LocalDate.of(2026, 12, 7);
        Job job = new Job();
        job.setHourlyRate(new BigDecimal("15.00"));

        WorkShift plannedShift = new WorkShift();
        plannedShift.setJob(job);
        plannedShift.setShiftDate(dayOff);
        plannedShift.setStartTime(LocalTime.of(9, 0));
        plannedShift.setEndTime(LocalTime.of(13, 0));
        plannedShift.setHoursWorked(new BigDecimal("4"));
        plannedShift.setStatus(ShiftStatus.PLANNED);

        SavingsGoal goal = new SavingsGoal();
        goal.setId(5L);
        goal.setPurpose("Tuition");
        goal.setTargetAmount(new BigDecimal("1200.00"));
        goal.setCurrentAmount(new BigDecimal("600.00"));
        goal.setTargetDate(dayOff.plusDays(60));
        goal.setDelayDays(2);
        goal.setActive(true);

        WorkShiftRepository shifts = mock(WorkShiftRepository.class);
        when(shifts.findAllByShiftDate(dayOff)).thenReturn(List.of(plannedShift));
        SavingsGoalRepository goals = mock(SavingsGoalRepository.class);
        when(goals.findAllByActiveTrue()).thenReturn(List.of(goal));
        WorkShiftService workShiftService = new WorkShiftService(
                shifts,
                mock(JobRepository.class),
                mock(StudyScheduleService.class),
                mock(SavingsGoalService.class));

        DayOffSimulatorService service = new DayOffSimulatorService(shifts, goals, workShiftService);
        DayOffSimulationResponse result = service.simulate(
                new DayOffSimulationRequest(dayOff, new BigDecimal("30.00")));

        assertEquals(new BigDecimal("60.00"), result.lostWages());
        assertEquals(new BigDecimal("90.00"), result.totalFinancialImpact());
        assertEquals(11, result.goals().get(0).daysDelayed());
        assertEquals(dayOff.plusDays(71), result.goals().get(0).projectedCompletionDate());
    }
}
