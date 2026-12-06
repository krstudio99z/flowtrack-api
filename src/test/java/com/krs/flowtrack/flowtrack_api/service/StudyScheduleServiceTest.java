package com.krs.flowtrack.flowtrack_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.krs.flowtrack.flowtrack_api.dto.FreeSlotResponse;
import com.krs.flowtrack.flowtrack_api.entity.StudySchedule;
import com.krs.flowtrack.flowtrack_api.entity.StudySchedule.ScheduleType;
import com.krs.flowtrack.flowtrack_api.repository.StudyScheduleRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class StudyScheduleServiceTest {

    @Test
    void freeSlotsExcludeRecurringClassAndMergeOccupiedTime() {
        LocalDate monday = LocalDate.of(2026, 12, 7);
        StudySchedule classSchedule = new StudySchedule();
        classSchedule.setStartTime(LocalTime.of(10, 0));
        classSchedule.setEndTime(LocalTime.of(12, 0));

        StudyScheduleRepository schedules = mock(StudyScheduleRepository.class);
        when(schedules.findAllByTypeAndDayOfWeek(ScheduleType.CLASS, DayOfWeek.MONDAY))
                .thenReturn(List.of(classSchedule));
        WorkShiftRepository shifts = mock(WorkShiftRepository.class);
        when(shifts.findAllByShiftDate(monday)).thenReturn(List.of());

        StudyScheduleService service = new StudyScheduleService(schedules, shifts);
        List<FreeSlotResponse> mondaySlots = service.findFreeSlots(
                        monday, LocalTime.of(8, 0), LocalTime.of(22, 0))
                .stream()
                .filter(slot -> slot.date().equals(monday))
                .toList();

        assertEquals(2, mondaySlots.size());
        assertEquals(LocalTime.of(8, 0), mondaySlots.get(0).startTime());
        assertEquals(LocalTime.of(10, 0), mondaySlots.get(0).endTime());
        assertEquals(LocalTime.of(12, 0), mondaySlots.get(1).startTime());
        assertEquals(LocalTime.of(22, 0), mondaySlots.get(1).endTime());
    }

    @Test
    void freeSlotsRequireMondayWeekStart() {
        StudyScheduleService service = new StudyScheduleService(
                mock(StudyScheduleRepository.class),
                mock(WorkShiftRepository.class));

        assertThrows(IllegalArgumentException.class, () -> service.findFreeSlots(
                LocalDate.of(2026, 12, 8), LocalTime.of(8, 0), LocalTime.of(22, 0)));
    }

    @Test
    void freeSlotsRejectNullInputs() {
        StudyScheduleService service = new StudyScheduleService(
                mock(StudyScheduleRepository.class),
                mock(WorkShiftRepository.class));

        assertThrows(IllegalArgumentException.class, () -> service.findFreeSlots(
                null, LocalTime.of(8, 0), LocalTime.of(22, 0)));
        assertThrows(IllegalArgumentException.class, () -> service.findFreeSlots(
                LocalDate.of(2026, 12, 7), null, LocalTime.of(22, 0)));
        assertThrows(IllegalArgumentException.class, () -> service.findFreeSlots(
                LocalDate.of(2026, 12, 7), LocalTime.of(8, 0), null));
    }
}
