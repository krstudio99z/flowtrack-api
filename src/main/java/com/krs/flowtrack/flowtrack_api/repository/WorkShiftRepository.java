package com.krs.flowtrack.flowtrack_api.repository;

import com.krs.flowtrack.flowtrack_api.entity.WorkShift;
import com.krs.flowtrack.flowtrack_api.entity.WorkShift.ShiftStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkShiftRepository extends JpaRepository<WorkShift, Long> {

    List<WorkShift> findAllByShiftDate(LocalDate shiftDate);

    List<WorkShift> findAllByShiftDateBetween(LocalDate startDate, LocalDate endDate);

    List<WorkShift> findAllByStatusAndShiftDateBetween(
            ShiftStatus status,
            LocalDate startDate,
            LocalDate endDate);

    List<WorkShift> findAllByStatusAndShiftDateGreaterThanEqual(ShiftStatus status, LocalDate date);

    boolean existsByJob_Id(Long jobId);
}
