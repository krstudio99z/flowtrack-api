package com.krs.flowtrack.flowtrack_api.dto;

import com.krs.flowtrack.flowtrack_api.entity.StudySchedule.ScheduleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public record StudyScheduleRequest(
        @NotBlank @Size(max = 150) String title,
        @NotNull ScheduleType type,
        DayOfWeek dayOfWeek,
        LocalDate scheduleDate,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @Size(max = 500) String location
) {
}
