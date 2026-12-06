package com.jobportal.repository;

import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Job} entities.
 */
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompanyId(Long companyId);

    List<Job> findByActiveTrue();

    List<Job> findByJobTypeAndActiveTrue(JobType jobType);

    List<Job> findByTitleContainingIgnoreCaseAndActiveTrue(String title);
}
