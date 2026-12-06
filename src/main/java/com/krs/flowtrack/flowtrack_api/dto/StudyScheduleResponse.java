package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.StudySchedule;
import com.krs.flowtrack.flowtrack_api.entity.StudySchedule.ScheduleType;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record StudyScheduleResponse(
        Long id,
        String title,
        ScheduleType type,
        DayOfWeek dayOfWeek,
        LocalDate scheduleDate,
        LocalTime startTime,
        LocalTime endTime,
        String location,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static StudyScheduleResponse from(StudySchedule schedule) {
        return new StudyScheduleResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getType(),
                schedule.getDayOfWeek(),
                schedule.getScheduleDate(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getLocation(),
                schedule.getCreatedAt(),
                schedule.getUpdatedAt());
    }
}
