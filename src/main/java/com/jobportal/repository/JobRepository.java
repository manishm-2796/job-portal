package com.jobportal.repository;

import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Job} entities.
 */
public interface JobRepository extends JpaRepository<Job, Long> {

    @EntityGraph(attributePaths = "company")
    Optional<Job> findWithCompanyById(Long id);

    @EntityGraph(attributePaths = "company")
    List<Job> findByCompanyId(Long companyId);

    @EntityGraph(attributePaths = "company")
    List<Job> findByActiveTrue();

    @EntityGraph(attributePaths = "company")
    List<Job> findByJobTypeAndActiveTrue(JobType jobType);

    @EntityGraph(attributePaths = "company")
    List<Job> findByTitleContainingIgnoreCaseAndActiveTrue(String title);
}
