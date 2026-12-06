package com.krs.flowtrack.flowtrack_api.repository;

import com.krs.flowtrack.flowtrack_api.entity.SavingsGoal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {

    List<SavingsGoal> findAllByActiveTrue();
}
