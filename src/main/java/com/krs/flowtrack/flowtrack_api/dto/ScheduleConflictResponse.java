package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.StudySchedule.ScheduleType;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleConflictResponse(
        Long scheduleId,
        String title,
        ScheduleType type,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime
) {
}
