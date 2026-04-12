# Agent Instructions - Java Backend

## Overview
Spring Boot 3.2 REST API backend for Facebook's user-facing application.
Java 21, Gradle build, PostgreSQL database, Redis cache.

## Project Structure
- `src/main/java/com/facebook/backend/` - Main application code
  - `controller/` - REST controllers (entry points)
  - `service/` - Business logic layer
  - `repository/` - Data access (Spring Data JPA)
  - `model/entity/` - JPA entities
  - `model/dto/` - Request/Response DTOs
  - `config/` - Spring configuration classes
  - `security/` - Security filters and providers
  - `exception/` - Exception handling
- `src/main/resources/` - Config files and migrations
- `src/test/` - Test files (mirror main structure)

## Commands
- Build: `./gradlew build`
- Test: `./gradlew test`
- Run: `./gradlew bootRun`
- Lint: `./gradlew checkstyleMain`
- Integration tests: `./gradlew integrationTest`

## Key Conventions
- DTOs use Java records
- Use `@Slf4j` for logging (Lombok)
- All services are constructor-injected (no field injection)
- Database changes only through Flyway migrations in `src/main/resources/db/migration/`
- REST endpoints follow `/api/v1/` prefix
- Tests use `@SpringBootTest` for integration, Mockito for unit
- Use `@Valid` on all request DTOs in controllers

## Boundaries
- Do NOT modify `SecurityConfig.java` without security team review
- Do NOT change Flyway migration files once merged
- Do NOT add dependencies without updating README
- `application.yml` contains sensitive config references - handle with care

## Testing Requirements
- Every new service method needs a unit test
- Every new controller endpoint needs an integration test
- Test naming: `should_expectedBehavior_when_condition()`
