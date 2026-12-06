# Job Portal

A backend RESTful application for a Job Portal built with Spring Boot, Spring Data JPA, Spring Security, and MySQL.

---

## 🛠 Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.3.5
- **Security:** Spring Security
- **Persistence:** Spring Data JPA / Hibernate
- **Database:** MySQL
- **Build Tool:** Apache Maven (Maven Wrapper included)
- **Utilities:** Project Lombok

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher installed
- MySQL Server installed and running
- Git

### Database Setup

Create a MySQL database (or let Hibernate create it automatically):
```sql
CREATE DATABASE IF NOT EXISTS job_portal;
```

### Environment Configuration

Copy `.env.example` to configure custom environment variables if needed:
- `DB_URL`: JDBC connection URL (default: `jdbc:mysql://localhost:3306/job_portal?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USER`: database username (default: `root`)
- `DB_PASSWORD`: your MySQL password (required, no default)
- `JWT_SECRET`: HMAC signing key for JWT tokens (at least 32 characters; a development default is configured in `application.yml`)
- `JWT_EXPIRATION_MS`: JWT token lifetime in milliseconds (default: `86400000`, i.e., 24 hours)
---

## 📦 Build & Run

### 1. Build the project
```bash
./mvnw clean install
```
*(On Windows Command Prompt / PowerShell, use `.\mvnw.cmd clean install`)*

### 2. Run the application
```bash
./mvnw spring-boot:run
```
*(On Windows Command Prompt / PowerShell, use `.\mvnw.cmd spring-boot:run`)*

The server will start on port `8081` by default.

---

## 🔍 API Endpoints

| Method | Endpoint                          | Description                               | Access              |
| ------ | --------------------------------- | ----------------------------------------- | ------------------- |
| `GET`  | `/api/health`                     | Application health check status           | Public              |
| `POST` | `/api/auth/register`              | Register a job seeker or recruiter        | Public              |
| `POST` | `/api/auth/login`                 | Authenticate and receive a JWT token      | Public              |
| `GET`  | `/api/auth/me`                    | Get current authenticated user profile    | Authenticated       |
| `GET`  | `/api/companies`                  | List companies (optional `?location=`)    | Public              |
| `GET`  | `/api/companies/{id}`             | Get company details                       | Public              |
| `POST` | `/api/companies`                  | Create a company                          | `RECRUITER`, `ADMIN` |
| `PUT`  | `/api/companies/{id}`             | Update a company                          | `RECRUITER`, `ADMIN` |
| `DELETE` | `/api/companies/{id}`           | Delete a company                          | `RECRUITER`, `ADMIN` |
| `GET`  | `/api/jobs`                       | List active jobs (`?jobType=`, `?title=`) | Public              |
| `GET`  | `/api/jobs/company/{companyId}`   | List jobs for a company                   | Public              |
| `GET`  | `/api/jobs/{id}`                  | Get job details                           | Public              |
| `POST` | `/api/jobs`                       | Create a job posting                      | `RECRUITER`, `ADMIN` |
| `PUT`  | `/api/jobs/{id}`                  | Update a job posting                      | `RECRUITER`, `ADMIN` |
| `DELETE` | `/api/jobs/{id}`                | Delete a job posting                      | `RECRUITER`, `ADMIN` |
| `POST` | `/api/applications`               | Apply to a job                            | `JOB_SEEKER`        |
| `GET`  | `/api/applications/me`            | View my submitted applications            | `JOB_SEEKER`        |
| `PATCH` | `/api/applications/{id}/withdraw` | Withdraw my application                  | `JOB_SEEKER`        |
| `GET`  | `/api/applications/job/{jobId}`   | View applications for a job               | `RECRUITER`, `ADMIN` |
| `PATCH` | `/api/applications/{id}/status`  | Update application review status          | `RECRUITER`, `ADMIN` |

---

## 🗄️ Data Model & ER Diagram

```mermaid
erDiagram
    ROLE ||--o{ USER : "assigned to"
    COMPANY ||--o{ JOB : "posts"
    JOB ||--o{ APPLICATION : "receives"
    USER ||--o{ APPLICATION : "submits"

    ROLE {
        bigint id PK
        varchar name UK
        varchar description
        datetime created_at
        datetime updated_at
    }

    USER {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar password
        varchar phone
        boolean enabled
        bigint role_id FK
        datetime created_at
        datetime updated_at
    }

    COMPANY {
        bigint id PK
        varchar name UK
        varchar description
        varchar website
        varchar location
        varchar industry
        datetime created_at
        datetime updated_at
    }

    JOB {
        bigint id PK
        varchar title
        text description
        varchar location
        varchar job_type
        decimal min_salary
        decimal max_salary
        boolean active
        date application_deadline
        bigint company_id FK
        datetime created_at
        datetime updated_at
    }

    APPLICATION {
        bigint id PK
        varchar status
        text cover_letter
        varchar resume_url
        bigint job_id FK
        bigint user_id FK
        datetime created_at
        datetime updated_at
    }
```

### Entities Explained Simply

- **Role**: Defines what kind of user someone is in the system (such as a job seeker, recruiter, or admin) so the app knows what actions they are allowed to perform.
- **User**: Represents a person with an account on the portal, storing their login details, contact info, assigned role, and the job applications they have submitted.
- **Company**: Represents an organization or employer that creates and manages job postings on the portal.
- **Job**: Represents an open position posted by a company, including the title, description, location, work type, salary range, and deadline.
- **Application**: Connects a user to a job they applied for, tracking the application's status (like applied, shortlisted, or hired) along with their cover letter and resume link.
