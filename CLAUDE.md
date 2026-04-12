# Claude Instructions

## Build
Run `mvn clean install` to build the project.

## Test
Run `mvn test` to execute all tests.
Use `mvn verify` for integration tests.

## Code Style
We use Google Java Style Guide. Run `mvn checkstyle:check` before committing.

## Database
Migrations are in `src/main/resources/migrations/` using Liquibase.
