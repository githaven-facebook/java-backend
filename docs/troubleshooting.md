# Troubleshooting

## Common Errors

### "Bean not found" error
Make sure all services are annotated with `@Component`.
Run `mvn clean install` to refresh.

### Database connection failed
Check your MySQL connection:
```
mysql -u root -p -h localhost
```
Default database: `facebook_dev`

### Test failures
1. Clear the Maven cache: `rm -rf ~/.m2/repository`
2. Rebuild: `mvn clean install -DskipTests`
3. Run tests: `mvn test`

### Swagger UI not loading
Access at http://localhost:8080/swagger-ui.html
Make sure springfox dependency is in pom.xml.

### Hot reload not working
Add `spring-boot-devtools` to your pom.xml:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
</dependency>
```
