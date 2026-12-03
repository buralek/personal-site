---
name: java-springboot
description: 'Best practices for developing applications with Spring Boot 4 hexagonal-architecture backend.'
---

# Spring Boot Best Practices
Your goal is to help me write high-quality Spring Boot applications by following established best practices.

## Project Setup & Structure
- **Build Tool:** Use Maven (`pom.xml`) or Gradle (`build.gradle`) for dependency management.
- **Starters:** Use Spring Boot starters (e.g., `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-oauth2-resource-server`, `spring-boot-starter-security`, `springdoc-openapi-starter-webmvc-ui`).
- **Immutables for value types:** Every DTO (request and response) and every domain model is an abstract class annotated `@Value.Immutable`, from `org.immutables:value` (annotation processor, `provided` scope). Create instances with the generated `Immutable<Name>.builder()`. Never use Lombok on a DTO or a domain model.
- **Lombok for beans and entities only:** `@RequiredArgsConstructor` and `@Slf4j` on Spring beans — services, controllers, adapters, mappers, configs. `@NoArgsConstructor(access = AccessLevel.PROTECTED)` and `@Getter` on JPA entities. Nothing else uses Lombok.
- **Package Structure:** Hexagonal (Ports & Adapters) with three top-level packages per feature:
    - `domain/` — pure business logic: `model/`, `service/`, `port/` (interfaces), `exception/`
    - `application/` — use-cases: `controller/`, `service/`, `dto/`, `mapper/`, `config/`, `handler/`
    - `infrastructure/` — JPA adapters: `persistent/entity/`, `persistent/repository/`, `persistent/adapter/`, `persistent/mapper/`

## Dependency Injection & Components
- **Constructor Injection:** Always use `@RequiredArgsConstructor`; declare all dependencies `private final`.
- **Stereotypes:** `@RestController` on controllers, `@Service` on application and domain services, `@Component` on infrastructure adapters and mappers.

## Configuration
- **`application.yaml`:** Prefer YAML over `.properties` for hierarchical readability.
- **Type-Safe Properties:** Bind custom config blocks with `@ConfigurationProperties` (e.g., `SampleThresholdProperties` for threshold values).
- **Secrets:** Never hardcode; inject via `@Value("${...}")` from environment variables or config files. Document which keys must be overridden in production.

## Application Layer
- **REST Design:** Design clear and consistent RESTful endpoints following the Zalando RESTful API Guidelines — binding for this repo, on both sides of the wire, per [api-design.md](../../../.claude/rules/api-design.md). Note the examples in this file and in [java-unit.md](java-unit.md) predate that rule and are not evidence of a conformant shape.
- **Swagger:** Annotate controllers with `@Tag`, operations with `@Operation`, schemas with `@Schema`. Use `springdoc-openapi-starter-webmvc-ui`.
- **DTOs:**
    - Every DTO is `@Value.Immutable` with `@JsonSerialize(as = Immutable<Name>.class)` and `@JsonDeserialize(as = Immutable<Name>.class)`.
    - Every DTO also carries `@Value.Style(forceJacksonPropertyNames = false)`. Without it, Immutables writes explicit `@JsonProperty` names, which bypass the global `snake_case` naming strategy.
    - Request DTOs: Bean Validation (`@NotNull`, `@Positive`, etc.) on the abstract accessors.
    - Use `@Schema` for documentation on every DTO.
    - Never expose JPA entities to the API layer.
- **Validation:** Annotate controller classes with `@Validated`. Use `@Valid` on `@RequestBody`. Use `@Min`/`@Max` on query params.
- **Error Handling:** Single `@RestControllerAdvice` that extends `ResponseEntityExceptionHandler`. Return RFC 7807 `ProblemDetail` for all errors. Override `handleMethodArgumentNotValid` and `handleHandlerMethodValidationException` to include structured field-level error lists.

## Domain Layer
- **Business Logic:** All rules live in `@Service` domain services. Domain services throw typed domain exceptions (e.g., `SampleNotFoundException(UUID id)`).
- **Ports:** Define repository interfaces in `domain/port/`. Infrastructure implements them; domain never imports infrastructure.
- **Models:** Use Immutables `@Value.Immutable` for domain models. They never carry Jackson annotations. Use `Instant` for timestamps, `ZoneId` for timezone, `UUID` for IDs.
- **Statelessness:** Services hold no mutable state.

## Infrastructure Layer
- **Adapters:** Implement domain port interfaces with `@Component`. Inject Spring Data JPA repositories and the `EntityMapper`.
- **JPA Entities:**
    - Annotate with `@Entity`.
    - Use `@NoArgsConstructor(access = AccessLevel.PROTECTED)` and `@Getter`.
    - Add `@Table(indexes = {...})` for columns used in queries/pagination.
    - Use `@ManyToOne(fetch = FetchType.LAZY)` for associations.
    - Expose no setters; use package-private or constructor-based mutation only.
- **Mappers at every boundary:**
    - `EntityMapper` (`@Component`): domain model ↔ JPA entity (infrastructure layer).
    - `SampleMapper`, `LocationMapper` (`@Service`): domain model ↔ response DTO (application layer).
    - All mappers use explicit builder calls — **do not use MapStruct**.
- **Custom Queries:** For complex queries, use `@Query` or the JPA Criteria API.

## Security
- **Spring Security:** Use Spring Security for authentication and authorization.
- **Password Encoding:** Always encode passwords using a strong hashing algorithm like BCrypt.
- **Input Sanitization:** Prevent SQL injection by using Spring Data JPA or parameterized queries. Prevent Cross-Site Scripting (XSS) by properly encoding output.

## Logging
- **SLF4J via `@Slf4j`** on every class that logs.
- Use parameterized messages: e.g., `log.info("Found [{}] samples", samples.size())`.
- Log at entry and exit of significant operations (create, update, delete, page fetch).

## Testing
- See [java-unit skill](../skills/java-unit/SKILL.md) for detailed testing instructions.