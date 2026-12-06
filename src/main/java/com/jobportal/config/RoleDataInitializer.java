package com.jobportal.config;

import com.jobportal.entity.Role;
import com.jobportal.entity.RoleName;
import com.jobportal.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Seeds default portal roles on application startup when absent.
 */
@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements ApplicationRunner {

    private static final Map<RoleName, String> DEFAULT_ROLES = Map.of(
            RoleName.ROLE_JOB_SEEKER, "Candidate searching and applying for jobs",
            RoleName.ROLE_RECRUITER, "Employer managing companies, job postings, and applications",
            RoleName.ROLE_ADMIN, "Platform administrator"
    );

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        DEFAULT_ROLES.forEach((roleName, description) -> {
            if (!roleRepository.existsByName(roleName)) {
                roleRepository.save(Role.builder()
                        .name(roleName)
                        .description(description)
                        .build());
            }
        });
    }
}
