package com.jobportal.service;

import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplicationStatusUpdateRequest;
import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Manages job application submissions, status updates, and withdrawals.
 */
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @Transactional
    public ApplicationResponse apply(ApplicationRequest request, String userEmail) {
        User applicant = findUserByEmailOrThrow(userEmail);
        Job job = jobRepository.findWithCompanyById(request.jobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + request.jobId()));

        if (!job.isActive()) {
            throw new BadRequestException("Cannot apply to an inactive job posting");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new BadRequestException("Application deadline has passed for this job");
        }
        if (applicationRepository.existsByJobIdAndApplicantId(job.getId(), applicant.getId())) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        Application application = Application.builder()
                .job(job)
                .applicant(applicant)
                .status(ApplicationStatus.APPLIED)
                .coverLetter(request.coverLetter())
                .resumeUrl(request.resumeUrl())
                .build();

        return toApplicationResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(String userEmail) {
        User applicant = findUserByEmailOrThrow(userEmail);
        return applicationRepository.findByApplicantId(applicant.getId()).stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsForJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found with id: " + jobId);
        }
        return applicationRepository.findByJobId(jobId).stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
        Application application = findApplicationOrThrow(applicationId);
        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BadRequestException("Cannot update status of a withdrawn application");
        }
        application.setStatus(request.status());
        return toApplicationResponse(applicationRepository.save(application));
    }

    @Transactional
    public ApplicationResponse withdraw(Long applicationId, String userEmail) {
        Application application = findApplicationOrThrow(applicationId);
        if (!application.getApplicant().getEmail().equalsIgnoreCase(userEmail)) {
            throw new UnauthorizedActionException("You can only withdraw your own application");
        }
        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new BadRequestException("Application has already been withdrawn");
        }
        application.setStatus(ApplicationStatus.WITHDRAWN);
        return toApplicationResponse(applicationRepository.save(application));
    }

    private User findUserByEmailOrThrow(String email) {
        return userRepository.findWithRoleByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private Application findApplicationOrThrow(Long id) {
        return applicationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private ApplicationResponse toApplicationResponse(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getStatus(),
                application.getCoverLetter(),
                application.getResumeUrl(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany().getName(),
                application.getApplicant().getId(),
                application.getApplicant().getFullName(),
                application.getApplicant().getEmail(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}
