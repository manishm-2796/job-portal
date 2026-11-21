# Job Portal

A backend RESTful application for a Job Portal built with Spring Boot, Spring Data JPA, Spring Security, and MySQL.

---

## 🛠 Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.3.5
- **Security:** Spring Security
- **Persistence:** Spring Data JPA / Hibernate
- **Database:** MySQL
- **Build Tool:** Apache Maven (Maven Wrapper included)
- **Utilities:** Project Lombok

---

## 🚀 Getting Started

### Prerequisites

- Java 21 or higher installed
- MySQL Server installed and running
- Git

### Database Setup

Create a MySQL database (or let Hibernate create it automatically):
```sql
CREATE DATABASE IF NOT EXISTS job_portal;
```

### Environment Configuration

Copy `.env.example` to configure custom environment variables if needed:
- `DB_URL`: JDBC Connection URL (defaults to `jdbc:mysql://localhost:3306/job_portal?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USER`: Database username (defaults to `root`)
- `DB_PASSWORD`: Database password (defaults to `root`)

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

| Method | Endpoint       | Description                     | Access |
| ------ | -------------- | ------------------------------- | ------ |
| `GET`  | `/api/health`  | Application health check status | Public |
