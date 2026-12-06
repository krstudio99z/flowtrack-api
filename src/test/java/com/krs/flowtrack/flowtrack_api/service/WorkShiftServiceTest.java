package com.krs.flowtrack.flowtrack_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.krs.flowtrack.flowtrack_api.entity.Job;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.repository.JobRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import java.math.BigDecimal;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class WorkShiftServiceTest {

    @Test
    void estimatesHourlyPayWithNightMultiplierTipsAndAllowance() {
        Job job = new Job();
        job.setHourlyRate(new BigDecimal("20.00"));
        job.setNightMultiplier(new BigDecimal("1.500"));

        WorkShift shift = new WorkShift();
        shift.setJob(job);
        shift.setHoursWorked(new BigDecimal("6.00"));
        shift.setTips(new BigDecimal("10.00"));
        shift.setAllowance(new BigDecimal("5.00"));
        shift.setNightShift(true);

        WorkShiftService service = new WorkShiftService(
                mock(WorkShiftRepository.class),
                mock(JobRepository.class),
                mock(StudyScheduleService.class),
                mock(SavingsGoalService.class));

        assertEquals(new BigDecimal("195.00"), service.estimateExpectedIncome(shift));
    }

    @Test
    void timeOverlapExcludesAdjacentShifts() {
        assertTrue(WorkShiftService.overlaps(
                LocalTime.of(9, 0), LocalTime.of(11, 0),
                LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertFalse(WorkShiftService.overlaps(
                LocalTime.of(9, 0), LocalTime.of(10, 0),
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }
}
