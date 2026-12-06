package com.jobportal.repository;

import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Application} entities.
 */
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @EntityGraph(attributePaths = {"job", "job.company", "applicant"})
    Optional<Application> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"job", "job.company", "applicant"})
    List<Application> findByApplicantId(Long applicantId);

    @EntityGraph(attributePaths = {"job", "job.company", "applicant"})
    List<Application> findByJobId(Long jobId);

    @EntityGraph(attributePaths = {"job", "job.company", "applicant"})
    List<Application> findByJobIdAndStatus(Long jobId, ApplicationStatus status);

    Optional<Application> findByJobIdAndApplicantId(Long jobId, Long applicantId);

    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);
}
