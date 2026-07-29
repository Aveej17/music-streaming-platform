# Progress - 2026-07-29 (Day-1)

## Identity Module

### Registration Flow
- Designed RegistrationService following Clean Architecture.
- Implemented user registration business logic.
- Added duplicate email validation.
- Integrated password hashing using PasswordEncoder.
- Added application-level logging for registration flow.
- Created request/response DTOs.

---

## Domain Model

### User Aggregate
- Implemented User domain model.
- Added separate constructors for:
    - New user creation
    - Restoring persisted users
- Fixed missing id assignment in restore constructor.

### Value Objects
- Email
    - Validation
    - Normalization (trim + lowercase)
- Password
    - Validation for password strength
    - Hashed password representation

---

## Persistence

- Created JPA entities.
- Added entity ↔ domain mapper.
- Implemented repository adapter.
- Configured UUID generation using JPA.

---

## Validation

- Added Bean Validation for incoming requests.
- Domain validation handled inside Value Objects.

---

## Configuration

### PostgreSQL

- Switched from local PostgreSQL to Neon PostgreSQL.
- Configured datasource successfully.
- Verified remote database connectivity.

### Flyway

- Added Flyway dependency.
- Investigated Flyway initialization errors.
- Learned:
    - baseline-on-migrate
    - flyway_schema_history
    - migration lifecycle
- Temporarily disabled Flyway until migrations are introduced.

### Hibernate

- Understood difference between:
    - validate
    - update
    - create
- Switched to temporary development configuration.

---

## Spring Security

- Added PasswordEncoder bean.
- Understood why Spring doesn't auto-configure PasswordEncoder.
- Successfully started application.
- Verified Spring Security default login page is active.

---

## Logging

- Established logging strategy:
    - Controller logs
    - Service logs
    - Repository DEBUG logs
- Avoid logging sensitive information (passwords).

---

## Production Configuration

- Configured:
    - Actuator
    - Logging levels
    - Spring profiles
- Discussed production-ready application.yml structure.

---

## Problems Solved Today

- Docker Compose auto-start issue.
- PostgreSQL connection failure.
- Neon datasource configuration.
- Flyway schema initialization errors.
- Hibernate schema validation errors.
- Missing PasswordEncoder bean.
- Application startup issues.

---

## Current Status

Application starts successfully.

Current limitation:
- Spring Security default login page is enabled.
- Flyway is temporarily disabled.
- Hibernate manages schema during development.

---

## Next Steps

- Configure SecurityFilterChain.
- Allow anonymous access to:
    - POST /api/v1/auth/register
- Disable default login page.
- Test registration endpoint using Postman.
- Introduce Flyway migrations.
- Switch Hibernate back to:
  ddl-auto=validate