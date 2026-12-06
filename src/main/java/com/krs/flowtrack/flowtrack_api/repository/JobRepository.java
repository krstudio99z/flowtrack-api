package com.krs.flowtrack.flowtrack_api.repository;

import com.krs.flowtrack.flowtrack_api.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {
}
