# Development Setup

## Prerequisites
- Java 11 (OpenJDK)
- Maven 3.8+
- Docker Desktop
- MySQL 5.7

## Quick Start
1. Clone the repo
2. Copy `application.properties.sample` to `application.properties`
3. Start MySQL: `docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:5.7`
4. Run: `mvn spring-boot:run`

## Testing
Run all tests: `mvn test`
Run integration tests: `mvn verify -Pintegration`

## Common Issues
- If you get "port already in use", kill the existing process: `kill -9 $(lsof -ti:8080)`
- For M1 Macs, use `colima` instead of Docker Desktop
