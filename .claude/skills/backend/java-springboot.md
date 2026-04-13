---
name: java-springboot
description: 'Get best practices for developing applications with Spring Boot.'
---

# Spring Boot Best Practices
Your goal is to help me write high-quality Spring Boot applications by following established best practices.

## Project Setup & Structure
- **Build Tool:** Use Maven (`pom.xml`) or Gradle (`build.gradle`) for dependency management.
- **Starters:** Use Spring Boot starters (e.g., `spring-boot-starter-web`, `spring-boot-starter-data-jpa`) to simplify dependency management.
- **Lombok** Use lombok for avoiding boilerplate code (e.g., `@RequiredArgsConstructor`, `@Slf4j`).
- **Package Structure:** Organize code by hexagonal architecture rather than by layer (e.g., `com.example.app.controller`, `com.example.app.service`).
- **Hexagonal Structure** Create in every feature module these packages: application, domain, infrastructure.

## Dependency Injection & Components
- **Constructor Injection:** Always use constructor-based injection for required dependencies. This makes components easier to test and dependencies explicit.
- **Immutability:** Declare dependency fields as `private final`.
- **Lombok** Use Lombok for DTO and Model classes. Use builder.
- **Component Stereotypes:** Use `@Component`, `@Service`, `@Repository`, and `@Controller`/`@RestController` annotations appropriately to define beans.

## Configuration
- **Externalized Configuration:** Use `application.yml` for configuration. YAML is often preferred for its readability and hierarchical structure.
- **Type-Safe Properties:** Use `@ConfigurationProperties` to bind configuration to strongly-typed Java objects.
- **Profiles:** Use Spring Profiles (`application-dev.yml`, `application-prod.yml`) to manage environment-specific configurations.
- **Secrets Management:** Do not hardcode secrets. Use environment variables, or a dedicated secret management tool like HashiCorp Vault or AWS Secrets Manager.

## Application package
- **RESTful APIs:** Design clear and consistent RESTful endpoints following Zalando REST API Guide.
- **Swagger UI** Use Swagger for REST documentation.
- **Response/Request wrappers** Use Response and Request wrappers and put DTOs in these classes.
- **DTOs (Data Transfer Objects):** Use DTOs to expose and consume data in the API layer. Do not expose JPA entities directly to the client.
- **Validation:** Use Java Bean Validation (JSR 380) with annotations (`@Valid`, `@NotNull`, `@Size`) on DTOs to validate request payloads.
- **Error Handling:** Implement a global exception handler using `@ControllerAdvice` and `@ExceptionHandler` to provide consistent error responses.

## Domain package
- **Business Logic:** Encapsulate all business logic within `@Service` classes.
- **Statelessness:** Services should be stateless.
- **Transaction Management:** Use `@Transactional` on service methods to manage database transactions declaratively. Apply it at the most granular level necessary. Use readOnly = true for methods with read only requests.

## Infrastructure package
- **Spring Data JPA:** Use Spring Data JPA repositories by extending `JpaRepository` or `CrudRepository` for standard database operations.
- **Custom Queries:** For complex queries, use `@Query` or the JPA Criteria API.
- **Projections:** Use DTO projections to fetch only the necessary data from the database.

## Logging
- **SLF4J:** Use the SLF4J API for logging from Lombok.
- **Parameterized Logging:** Use parameterized messages (`logger.info("Processing user [{}]...", userId);`) instead of string concatenation to improve performance.

## Testing
- **Unit skills** Check java-unit.md skill to get more detailed instructions.

## Security
- **Spring Security:** Use Spring Security for authentication and authorization.
- **Password Encoding:** Always encode passwords using a strong hashing algorithm like BCrypt.
- **Input Sanitization:** Prevent SQL injection by using Spring Data JPA or parameterized queries. Prevent Cross-Site Scripting (XSS) by properly encoding output.