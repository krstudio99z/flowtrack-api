package com.krs.flowtrack.flowtrack_api.service;

import com.krs.flowtrack.flowtrack_api.dto.JobRequest;
import com.krs.flowtrack.flowtrack_api.dto.JobResponse;
import com.krs.flowtrack.flowtrack_api.entity.Job;
import com.krs.flowtrack.flowtrack_api.exception.BusinessRuleException;
import com.krs.flowtrack.flowtrack_api.repository.JobRepository;
import com.krs.flowtrack.flowtrack_api.repository.WorkShiftRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final WorkShiftRepository workShiftRepository;

    public JobService(JobRepository jobRepository, WorkShiftRepository workShiftRepository) {
        this.jobRepository = jobRepository;
        this.workShiftRepository = workShiftRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> findAll() {
        return jobRepository.findAll().stream().map(JobResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public JobResponse findById(Long id) {
        return JobResponse.from(getJob(id));
    }

    public JobResponse create(JobRequest request) {
        validatePayRule(request);
        Job job = new Job();
        apply(job, request);
        return JobResponse.from(jobRepository.save(job));
    }

    public JobResponse update(Long id, JobRequest request) {
        validatePayRule(request);
        Job job = getJob(id);
        apply(job, request);
        return JobResponse.from(jobRepository.save(job));
    }

    public void delete(Long id) {
        Job job = getJob(id);
        if (workShiftRepository.existsByJob_Id(id)) {
            throw new BusinessRuleException("Cannot delete a job that has work shifts");
        }
        jobRepository.delete(job);
    }

    private Job getJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Job " + id + " was not found"));
    }

    private void apply(Job job, JobRequest request) {
        job.setName(request.name().trim());
        job.setEmployer(request.employer());
        job.setHourlyRate(request.hourlyRate());
        job.setNightMultiplier(request.nightMultiplier());
        job.setHolidayMultiplier(request.holidayMultiplier());
        job.setFixedShiftPay(request.fixedShiftPay());
        job.setDefaultAllowance(request.defaultAllowance());
        if (request.active() != null) {
            job.setActive(request.active());
        }
    }

    private void validatePayRule(JobRequest request) {
        if (request.hourlyRate() == null && request.fixedShiftPay() == null) {
            throw new IllegalArgumentException("Either hourlyRate or fixedShiftPay is required");
        }
    }
}
