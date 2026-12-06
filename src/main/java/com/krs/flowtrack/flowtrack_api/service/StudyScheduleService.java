package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.FreeSlotResponse;
import com.krs.flowtrack.flowtrack_api.dto.ScheduleConflictResponse;
import com.krs.flowtrack.flowtrack_api.dto.StudyScheduleRequest;
import com.krs.flowtrack.flowtrack_api.dto.StudyScheduleResponse;
import com.krs.flowtrack.flowtrack_api.entity.StudySchedule;
import com.krs.flowtrack.flowtrack_api.entity.StudySchedule.ScheduleType;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import com.krs.flowtrack.flowtrack_api.exception.BusinessRuleException;
import com.krs.flowtrack.flowtrack_api.repository.StudyScheduleRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudyScheduleService {

    private final StudyScheduleRepository studyScheduleRepository;
    private final WorkShiftRepository workShiftRepository;

    public StudyScheduleService(
            StudyScheduleRepository studyScheduleRepository,
            WorkShiftRepository workShiftRepository) {
        this.studyScheduleRepository = studyScheduleRepository;
        this.workShiftRepository = workShiftRepository;
    }

    @Transactional(readOnly = true)
    public List<StudyScheduleResponse> findAll() {
        return studyScheduleRepository.findAll().stream().map(StudyScheduleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public StudyScheduleResponse findById(Long id) {
        return StudyScheduleResponse.from(getSchedule(id));
    }

    public StudyScheduleResponse create(StudyScheduleRequest request) {
        validateRequest(request);
        StudySchedule schedule = new StudySchedule();
        apply(schedule, request);
        validateNoWorkShiftConflict(schedule);
        return StudyScheduleResponse.from(studyScheduleRepository.save(schedule));
    }

    public StudyScheduleResponse update(Long id, StudyScheduleRequest request) {
        validateRequest(request);
        StudySchedule schedule = getSchedule(id);
        apply(schedule, request);
        validateNoWorkShiftConflict(schedule);
        return StudyScheduleResponse.from(studyScheduleRepository.save(schedule));
    }

    public void delete(Long id) {
        studyScheduleRepository.delete(getSchedule(id));
    }

    @Transactional(readOnly = true)
    public List<ScheduleConflictResponse> checkScheduleConflict(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {
        List<StudySchedule> schedules = new ArrayList<>();
        schedules.addAll(studyScheduleRepository.findAllByTypeAndDayOfWeek(
                ScheduleType.CLASS, date.getDayOfWeek()));
        schedules.addAll(studyScheduleRepository.findAllByTypeAndScheduleDate(
                ScheduleType.EXAM, date));

        return schedules.stream()
                .filter(schedule -> overlaps(startTime, endTime, schedule.getStartTime(), schedule.getEndTime()))
                .map(schedule -> new ScheduleConflictResponse(
                        schedule.getId(),
                        schedule.getTitle(),
                        schedule.getType(),
                        schedule.getType() == ScheduleType.EXAM ? schedule.getScheduleDate() : date,
                        schedule.getStartTime(),
                        schedule.getEndTime()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FreeSlotResponse> findFreeSlots(
            LocalDate weekStart,
            LocalTime dayStart,
            LocalTime dayEnd) {
        if (weekStart == null || dayStart == null || dayEnd == null) {
            throw new IllegalArgumentException("weekStart, dayStart and dayEnd are required");
        }
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("weekStart must be a Monday");
        }
        if (!dayStart.isBefore(dayEnd)) {
            throw new IllegalArgumentException("dayStart must be earlier than dayEnd");
        }

        List<FreeSlotResponse> freeSlots = new ArrayList<>();
        for (int day = 0; day < 7; day++) {
            LocalDate date = weekStart.plusDays(day);
            List<TimeRange> occupied = new ArrayList<>();

            studyScheduleRepository.findAllByTypeAndDayOfWeek(ScheduleType.CLASS, date.getDayOfWeek())
                    .forEach(schedule -> occupied.add(new TimeRange(schedule.getStartTime(), schedule.getEndTime())));
            studyScheduleRepository.findAllByTypeAndScheduleDate(ScheduleType.EXAM, date)
                    .forEach(schedule -> occupied.add(new TimeRange(schedule.getStartTime(), schedule.getEndTime())));
            workShiftRepository.findAllByShiftDate(date).stream()
                    .filter(shift -> shift.getStatus() != ShiftStatus.CANCELED)
                    .forEach(shift -> occupied.add(new TimeRange(shift.getStartTime(), shift.getEndTime())));

            freeSlots.addAll(findDayFreeSlots(date, dayStart, dayEnd, occupied));
        }
        return freeSlots;
    }

    private List<FreeSlotResponse> findDayFreeSlots(
            LocalDate date,
            LocalTime dayStart,
            LocalTime dayEnd,
            List<TimeRange> occupied) {
        List<TimeRange> relevant = occupied.stream()
                .filter(range -> range.start().isBefore(dayEnd) && range.end().isAfter(dayStart))
                .sorted(Comparator.comparing(range -> range.start().isBefore(dayStart) ? dayStart : range.start()))
                .toList();

        List<FreeSlotResponse> free = new ArrayList<>();
        LocalTime cursor = dayStart;
        for (TimeRange range : relevant) {
            LocalTime start = range.start().isBefore(dayStart) ? dayStart : range.start();
            LocalTime end = range.end().isAfter(dayEnd) ? dayEnd : range.end();
            if (start.isAfter(cursor)) {
                free.add(new FreeSlotResponse(date, date.getDayOfWeek(), cursor, start));
            }
            if (end.isAfter(cursor)) {
                cursor = end;
            }
        }
        if (cursor.isBefore(dayEnd)) {
            free.add(new FreeSlotResponse(date, date.getDayOfWeek(), cursor, dayEnd));
        }
        return free;
    }

    private void validateNoWorkShiftConflict(StudySchedule schedule) {
        List<WorkShift> shifts = new ArrayList<>();
        if (schedule.getType() == ScheduleType.EXAM) {
            shifts.addAll(workShiftRepository.findAllByShiftDate(schedule.getScheduleDate()));
        } else {
            shifts.addAll(workShiftRepository.findAllByStatusAndShiftDateGreaterThanEqual(
                    ShiftStatus.PLANNED, LocalDate.now()));
            shifts.addAll(workShiftRepository.findAllByStatusAndShiftDateGreaterThanEqual(
                    ShiftStatus.COMPLETED, LocalDate.now()));
        }

        boolean conflict = shifts.stream()
                .filter(shift -> shift.getStatus() != ShiftStatus.CANCELED)
                .filter(shift -> schedule.getType() == ScheduleType.EXAM
                        ? shift.getShiftDate().equals(schedule.getScheduleDate())
                        : shift.getShiftDate().getDayOfWeek() == schedule.getDayOfWeek())
                .anyMatch(shift -> overlaps(
                        schedule.getStartTime(), schedule.getEndTime(),
                        shift.getStartTime(), shift.getEndTime()));
        if (conflict) {
            throw new BusinessRuleException("Study schedule conflicts with an existing work shift");
        }
    }

    private void validateRequest(StudyScheduleRequest request) {
        if (!request.startTime().isBefore(request.endTime())) {
            throw new IllegalArgumentException("endTime must be later than startTime");
        }
        if (request.type() == ScheduleType.CLASS
                && (request.dayOfWeek() == null || request.scheduleDate() != null)) {
            throw new IllegalArgumentException("A class requires dayOfWeek and must not have scheduleDate");
        }
        if (request.type() == ScheduleType.EXAM
                && (request.scheduleDate() == null || request.dayOfWeek() != null)) {
            throw new IllegalArgumentException("An exam requires scheduleDate and must not have dayOfWeek");
        }
    }

    private void apply(StudySchedule schedule, StudyScheduleRequest request) {
        schedule.setTitle(request.title().trim());
        schedule.setType(request.type());
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setScheduleDate(request.scheduleDate());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setLocation(request.location());
    }

    private StudySchedule getSchedule(Long id) {
        return studyScheduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Study schedule " + id + " was not found"));
    }

    private boolean overlaps(LocalTime firstStart, LocalTime firstEnd, LocalTime secondStart, LocalTime secondEnd) {
        return firstStart.isBefore(secondEnd) && firstEnd.isAfter(secondStart);
    }

    private record TimeRange(LocalTime start, LocalTime end) {
    }
}
