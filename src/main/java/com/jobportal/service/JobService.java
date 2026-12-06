package com.jobportal.service;

import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Manages job postings and search queries.
 */
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    @Transactional
    public JobResponse createJob(JobRequest request) {
        validateSalaryRange(request.minSalary(), request.maxSalary());
        Company company = findCompanyOrThrow(request.companyId());

        Job job = Job.builder()
                .title(request.title().trim())
                .description(request.description())
                .location(request.location().trim())
                .jobType(request.jobType())
                .minSalary(request.minSalary())
                .maxSalary(request.maxSalary())
                .active(request.active() != null ? request.active() : true)
                .applicationDeadline(request.applicationDeadline())
                .company(company)
                .build();

        return toJobResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getActiveJobs(JobType jobType, String title) {
        List<Job> jobs;
        if (title != null && !title.isBlank()) {
            jobs = jobRepository.findByTitleContainingIgnoreCaseAndActiveTrue(title.trim());
        } else if (jobType != null) {
            jobs = jobRepository.findByJobTypeAndActiveTrue(jobType);
        } else {
            jobs = jobRepository.findByActiveTrue();
        }
        return jobs.stream().map(this::toJobResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getJobsByCompany(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new ResourceNotFoundException("Company not found with id: " + companyId);
        }
        return jobRepository.findByCompanyId(companyId).stream()
                .map(this::toJobResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        return toJobResponse(findJobOrThrow(id));
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        validateSalaryRange(request.minSalary(), request.maxSalary());
        Job job = findJobOrThrow(id);
        Company company = findCompanyOrThrow(request.companyId());

        job.setTitle(request.title().trim());
        job.setDescription(request.description());
        job.setLocation(request.location().trim());
        job.setJobType(request.jobType());
        job.setMinSalary(request.minSalary());
        job.setMaxSalary(request.maxSalary());
        if (request.active() != null) {
            job.setActive(request.active());
        }
        job.setApplicationDeadline(request.applicationDeadline());
        job.setCompany(company);

        return toJobResponse(jobRepository.save(job));
    }

    @Transactional
    public void deleteJob(Long id) {
        Job job = findJobOrThrow(id);
        jobRepository.delete(job);
    }

    private void validateSalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        if (minSalary != null && maxSalary != null && minSalary.compareTo(maxSalary) > 0) {
            throw new BadRequestException("Minimum salary cannot exceed maximum salary");
        }
    }

    private Company findCompanyOrThrow(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + companyId));
    }

    private Job findJobOrThrow(Long id) {
        return jobRepository.findWithCompanyById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    private JobResponse toJobResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getJobType(),
                job.getMinSalary(),
                job.getMaxSalary(),
                job.isActive(),
                job.getApplicationDeadline(),
                job.getCompany().getId(),
                job.getCompany().getName(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}
