package com.krs.flowtrack.flowtrack_api.repository;

import com.krs.flowtrack.flowtrack_api.entity.StudySchedule;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyScheduleRepository extends JpaRepository<StudySchedule, Long> {

    List<StudySchedule> findAllByTypeAndDayOfWeek(StudySchedule.ScheduleType type, DayOfWeek dayOfWeek);

    List<StudySchedule> findAllByTypeAndScheduleDate(
            StudySchedule.ScheduleType type,
            LocalDate scheduleDate);

}
