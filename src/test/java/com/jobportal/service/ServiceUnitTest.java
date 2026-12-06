package com.jobportal.service;

import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.AuthResponse;
import com.jobportal.dto.JobRequest;
import com.jobportal.dto.RegisterRequest;
import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.Company;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import com.jobportal.entity.Role;
import com.jobportal.entity.RoleName;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CompanyRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.RoleRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceUnitTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;
    @InjectMocks
    private JobService jobService;
    @InjectMocks
    private ApplicationService applicationService;

    @Test
    void registerShouldDefaultToJobSeekerAndRejectAdminSelfRegistration() {
        Role seekerRole = Role.builder().id(1L).name(RoleName.ROLE_JOB_SEEKER).build();
        when(userRepository.existsByEmail("seeker@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.ROLE_JOB_SEEKER)).thenReturn(Optional.of(seekerRole));
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(jwtService.generateToken(any())).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse response = authService.register(
                new RegisterRequest("Seeker User", "Seeker@Example.com", "password123", null, null));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.user().role()).isEqualTo(RoleName.ROLE_JOB_SEEKER);
        assertThat(response.user().email()).isEqualTo("seeker@example.com");

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("Admin User", "admin@example.com", "password123", null, RoleName.ROLE_ADMIN)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void createJobShouldRejectInvertedSalaryRange() {
        JobRequest request = new JobRequest(
                "Backend Dev",
                "Java + Spring",
                "Remote",
                JobType.FULL_TIME,
                new BigDecimal("150000"),
                new BigDecimal("100000"),
                true,
                LocalDate.now().plusDays(10),
                1L
        );

        assertThatThrownBy(() -> jobService.createJob(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Minimum salary");
    }

    @Test
    void applyShouldRejectDuplicateAndInactiveJobsAndWithdrawShouldCheckOwner() {
        Role seekerRole = Role.builder().id(1L).name(RoleName.ROLE_JOB_SEEKER).build();
        User seeker = User.builder().id(1L).fullName("Alex").email("alex@example.com").password("p").role(seekerRole).build();
        Company company = Company.builder().id(1L).name("Acme").location("NY").build();
        Job activeJob = Job.builder().id(5L).title("Dev").description("D").location("NY").jobType(JobType.FULL_TIME).active(true).company(company).build();
        Job inactiveJob = Job.builder().id(6L).title("Old").description("D").location("NY").jobType(JobType.FULL_TIME).active(false).company(company).build();

        when(userRepository.findWithRoleByEmail("alex@example.com")).thenReturn(Optional.of(seeker));
        when(jobRepository.findWithCompanyById(6L)).thenReturn(Optional.of(inactiveJob));
        assertThatThrownBy(() -> applicationService.apply(new ApplicationRequest(6L, "Hi", null), "alex@example.com"))
                .isInstanceOf(BadRequestException.class);

        when(jobRepository.findWithCompanyById(5L)).thenReturn(Optional.of(activeJob));
        when(applicationRepository.existsByJobIdAndApplicantId(5L, 1L)).thenReturn(true);
        assertThatThrownBy(() -> applicationService.apply(new ApplicationRequest(5L, "Hi", null), "alex@example.com"))
                .isInstanceOf(DuplicateResourceException.class);

        Application otherUsersApp = Application.builder()
                .id(9L)
                .job(activeJob)
                .applicant(User.builder().id(2L).email("other@example.com").build())
                .status(ApplicationStatus.APPLIED)
                .build();
        when(applicationRepository.findWithDetailsById(9L)).thenReturn(Optional.of(otherUsersApp));
        assertThatThrownBy(() -> applicationService.withdraw(9L, "alex@example.com"))
                .isInstanceOf(UnauthorizedActionException.class);
    }
}
