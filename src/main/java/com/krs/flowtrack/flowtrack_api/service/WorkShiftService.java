package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.WeeklyShiftRequest;
import com.krs.flowtrack.flowtrack_api.dto.WorkShiftRequest;
import com.krs.flowtrack.flowtrack_api.dto.WorkShiftResponse;
import com.krs.flowtrack.flowtrack_api.dto.ScheduleConflictResponse;
import com.krs.flowtrack.flowtrack_api.entity.Job;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.exception.BusinessRuleException;
import com.krs.flowtrack.flowtrack_api.repository.JobRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WorkShiftService {

    private static final BigDecimal ONE = BigDecimal.ONE;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final WorkShiftRepository workShiftRepository;
    private final JobRepository jobRepository;
    private final StudyScheduleService studyScheduleService;
    private final SavingsGoalService savingsGoalService;

    public WorkShiftService(
            WorkShiftRepository workShiftRepository,
            JobRepository jobRepository,
            StudyScheduleService studyScheduleService,
            SavingsGoalService savingsGoalService) {
        this.workShiftRepository = workShiftRepository;
        this.jobRepository = jobRepository;
        this.studyScheduleService = studyScheduleService;
        this.savingsGoalService = savingsGoalService;
    }

    @Transactional(readOnly = true)
    public List<WorkShiftResponse> findAll() {
        return workShiftRepository.findAll().stream().map(WorkShiftResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public WorkShiftResponse findById(Long id) {
        return WorkShiftResponse.from(getShift(id));
    }

    public WorkShiftResponse create(WorkShiftRequest request) {
        Job job = getJob(request.jobId());
        WorkShift shift = new WorkShift();
        apply(shift, job, request, null);
        WorkShift saved = workShiftRepository.save(shift);
        savingsGoalService.recalculateActiveGoals();
        return WorkShiftResponse.from(saved);
    }

    public WorkShiftResponse update(Long id, WorkShiftRequest request) {
        WorkShift shift = getShift(id);
        Job job = getJob(request.jobId());
        apply(shift, job, request, shift.getStatus());
        WorkShift saved = workShiftRepository.save(shift);
        savingsGoalService.recalculateActiveGoals();
        return WorkShiftResponse.from(saved);
    }

    public List<WorkShiftResponse> createWeekly(WeeklyShiftRequest request) {
        Job job = getJob(request.jobId());
        List<WorkShiftResponse> shifts = new java.util.ArrayList<>();
        for (int week = 0; week < request.numberOfWeeks(); week++) {
            WorkShift shift = new WorkShift();
            LocalDate date = request.firstShiftDate().plusWeeks(week);
            WorkShiftRequest oneShift = new WorkShiftRequest(
                    request.jobId(),
                    date,
                    request.startTime(),
                    request.endTime(),
                    request.status(),
                    request.hoursWorked(),
                    request.tips(),
                    request.allowance(),
                    request.actualIncome(),
                    request.nightShift(),
                    request.holidayShift(),
                    request.notes());
            apply(shift, job, oneShift, null);
            shifts.add(WorkShiftResponse.from(workShiftRepository.save(shift)));
        }
        savingsGoalService.recalculateActiveGoals();
        return shifts;
    }

    public void delete(Long id) {
        workShiftRepository.delete(getShift(id));
        savingsGoalService.recalculateActiveGoals();
    }

    @Transactional(readOnly = true)
    public BigDecimal estimateExpectedIncome(WorkShift shift) {
        BigDecimal multiplier = resolveMultiplier(shift);
        BigDecimal pay;
        if (shift.getJob().getFixedShiftPay() != null) {
            pay = shift.getJob().getFixedShiftPay().multiply(multiplier);
        } else if (shift.getJob().getHourlyRate() != null) {
            BigDecimal hours = shift.getHoursWorked() == null
                    ? hoursBetween(shift.getStartTime(), shift.getEndTime())
                    : shift.getHoursWorked();
            pay = shift.getJob().getHourlyRate().multiply(hours).multiply(multiplier);
        } else {
            pay = ZERO;
        }

        BigDecimal tips = shift.getTips() == null ? ZERO : shift.getTips();
        BigDecimal allowance = shift.getAllowance() == null ? ZERO : shift.getAllowance();
        return pay.add(tips).add(allowance).setScale(2, RoundingMode.HALF_UP);
    }

    private void apply(WorkShift shift, Job job, WorkShiftRequest request, ShiftStatus previousStatus) {
        validateTimeRange(request.startTime(), request.endTime());
        ShiftStatus status = request.status() == null
                ? (previousStatus == null ? ShiftStatus.PLANNED : previousStatus)
                : request.status();
        if (!job.isActive() && status == ShiftStatus.PLANNED) {
            throw new BusinessRuleException("Cannot schedule a shift for an inactive job");
        }
        if (status != ShiftStatus.COMPLETED && request.actualIncome() != null) {
            throw new IllegalArgumentException("actualIncome can only be set for a completed shift");
        }

        if (status != ShiftStatus.CANCELED) {
            List<ScheduleConflictResponse> conflicts = studyScheduleService.checkScheduleConflict(
                    request.shiftDate(), request.startTime(), request.endTime());
            if (!conflicts.isEmpty()) {
                throw new BusinessRuleException("Work shift conflicts with a study schedule or exam");
            }
            validateNoOverlappingShift(request.shiftDate(), request.startTime(), request.endTime(), shift.getId());
        }

        shift.setJob(job);
        shift.setShiftDate(request.shiftDate());
        shift.setStartTime(request.startTime());
        shift.setEndTime(request.endTime());
        shift.setStatus(status);
        shift.setHoursWorked(request.hoursWorked());
        shift.setTips(request.tips() == null ? ZERO : request.tips());
        shift.setAllowance(request.allowance() == null
                ? (job.getDefaultAllowance() == null ? ZERO : job.getDefaultAllowance())
                : request.allowance());
        shift.setNightShift(request.nightShift());
        shift.setHolidayShift(request.holidayShift());
        shift.setNotes(request.notes());
        shift.setExpectedIncome(estimateExpectedIncome(shift));
        shift.setActualIncome(status == ShiftStatus.COMPLETED
                ? (request.actualIncome() == null ? shift.getExpectedIncome() : request.actualIncome())
                : null);
    }

    private void validateNoOverlappingShift(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Long currentShiftId) {
        boolean overlaps = workShiftRepository.findAllByShiftDate(date).stream()
                .filter(shift -> !shift.getStatus().equals(ShiftStatus.CANCELED))
                .filter(shift -> currentShiftId == null || !shift.getId().equals(currentShiftId))
                .anyMatch(shift -> overlaps(
                        startTime, endTime, shift.getStartTime(), shift.getEndTime()));
        if (overlaps) {
            throw new BusinessRuleException("Work shift overlaps another active work shift");
        }
    }

    private WorkShift getShift(Long id) {
        return workShiftRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Work shift " + id + " was not found"));
    }

    private Job getJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Job " + id + " was not found"));
    }

    private BigDecimal resolveMultiplier(WorkShift shift) {
        if (shift.isHolidayShift() && shift.getJob().getHolidayMultiplier() != null) {
            return shift.getJob().getHolidayMultiplier();
        }
        if (shift.isNightShift() && shift.getJob().getNightMultiplier() != null) {
            return shift.getJob().getNightMultiplier();
        }
        return ONE;
    }

    private BigDecimal hoursBetween(LocalTime start, LocalTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        return BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
    }

    static boolean overlaps(LocalTime firstStart, LocalTime firstEnd, LocalTime secondStart, LocalTime secondEnd) {
        return firstStart.isBefore(secondEnd) && firstEnd.isAfter(secondStart);
    }

    private void validateTimeRange(LocalTime startTime, LocalTime endTime) {
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("endTime must be later than startTime");
        }
    }
}
