package com.jobportal.entity;

import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EntityModelTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void allJpaRelationsShouldUseLazyFetch() {
        for (Class<?> entityClass : new Class<?>[]{User.class, Role.class, Company.class, Job.class, Application.class}) {
            for (Field field : entityClass.getDeclaredFields()) {
                ManyToOne manyToOne = field.getAnnotation(ManyToOne.class);
                if (manyToOne != null) {
                    assertThat(manyToOne.fetch())
                            .as("%s.%s @ManyToOne fetch", entityClass.getSimpleName(), field.getName())
                            .isEqualTo(FetchType.LAZY);
                }

                OneToMany oneToMany = field.getAnnotation(OneToMany.class);
                if (oneToMany != null) {
                    assertThat(oneToMany.fetch())
                            .as("%s.%s @OneToMany fetch", entityClass.getSimpleName(), field.getName())
                            .isEqualTo(FetchType.LAZY);
                }
            }
        }
    }

    @Test
    void validEntitiesShouldPassBeanValidation() {
        Role role = Role.builder()
                .name(RoleName.ROLE_JOB_SEEKER)
                .description("Job seeker role")
                .build();

        User user = User.builder()
                .fullName("Manish Mishra")
                .email("manish@example.com")
                .password("securePass123")
                .role(role)
                .build();

        Company company = Company.builder()
                .name("Acme Corp")
                .location("Bengaluru")
                .industry("Software")
                .build();

        Job job = Job.builder()
                .title("Backend Engineer")
                .description("Build Spring Boot APIs")
                .location("Remote")
                .jobType(JobType.FULL_TIME)
                .minSalary(new BigDecimal("100000.00"))
                .maxSalary(new BigDecimal("150000.00"))
                .company(company)
                .build();

        Application application = Application.builder()
                .job(job)
                .applicant(user)
                .resumeUrl("https://example.com/resume.pdf")
                .build();

        assertThat(validator.validate(role)).isEmpty();
        assertThat(validator.validate(user)).isEmpty();
        assertThat(validator.validate(company)).isEmpty();
        assertThat(validator.validate(job)).isEmpty();
        assertThat(validator.validate(application)).isEmpty();
    }

    @Test
    void invalidUserAndJobShouldFailBeanValidation() {
        User invalidUser = User.builder()
                .fullName("")
                .email("not-an-email")
                .password("short")
                .build();

        Set<ConstraintViolation<User>> userViolations = validator.validate(invalidUser);
        assertThat(userViolations).isNotEmpty();

        Job invalidJob = Job.builder()
                .title(" ")
                .description("")
                .location("")
                .minSalary(new BigDecimal("-10.00"))
                .build();

        Set<ConstraintViolation<Job>> jobViolations = validator.validate(invalidJob);
        assertThat(jobViolations).isNotEmpty();
    }

    @Test
    void lifecycleCallbacksShouldSetTimestampsAndHelperMethodsShouldSyncRelations() {
        Role role = Role.builder().name(RoleName.ROLE_JOB_SEEKER).build();
        role.onCreate();
        assertThat(role.getCreatedAt()).isNotNull();
        assertThat(role.getUpdatedAt()).isEqualTo(role.getCreatedAt());

        role.onUpdate();
        assertThat(role.getUpdatedAt()).isAfterOrEqualTo(role.getCreatedAt());

        Company company = Company.builder().name("Acme").location("Remote").build();
        Job job = Job.builder().title("Java Dev").description("Desc").location("Remote").jobType(JobType.REMOTE).build();
        company.addJob(job);
        assertThat(company.getJobs()).containsExactly(job);
        assertThat(job.getCompany()).isSameAs(company);

        User user = User.builder().fullName("Alex").email("alex@example.com").password("password123").role(role).build();
        Application application = Application.builder().build();
        job.addApplication(application);
        user.addApplication(application);
        assertThat(job.getApplications()).containsExactly(application);
        assertThat(user.getApplications()).containsExactly(application);
        assertThat(application.getJob()).isSameAs(job);
        assertThat(application.getApplicant()).isSameAs(user);
    }
}
