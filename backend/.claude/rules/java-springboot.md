---
name: java-springboot
description: 'Best practices for developing applications with Spring Boot 4 hexagonal-architecture backend.'
---

# Spring Boot Best Practices
Your goal is to help me write high-quality Spring Boot applications by following established best practices.

## Project Setup & Structure
- **Build Tool:** Use Maven (`pom.xml`) or Gradle (`build.gradle`) for dependency management.
- **Starters:** Use Spring Boot starters (e.g., `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-oauth2-resource-server`, `spring-boot-starter-security`, `springdoc-openapi-starter-webmvc-ui`).
- **Records with Immutables builders for value types:** Every DTO (request and response) and every domain model is a Java `record` annotated `@Value.Builder`, from `org.immutables:value` (annotation processor, `provided` scope). Create instances with the generated builder: `new <Name>Builder()…build()`. The builder rejects a missing attribute; a direct constructor call does not, so production code always builds through the builder. Never use `@Value.Immutable`, and never use Lombok on a DTO or a domain model.
- **Records own their invariants:** a record neither copies collections nor rejects `null`. A record with a collection component copies it with `List.copyOf` in a compact constructor.
- **Lombok for beans and entities only:** `@RequiredArgsConstructor` and `@Slf4j` on Spring beans — services, controllers, adapters, mappers, configs. `@NoArgsConstructor(access = AccessLevel.PROTECTED)`, `@Getter`, `@Builder` and `@AllArgsConstructor(access = AccessLevel.PRIVATE)` on JPA entities. Nothing else uses Lombok.
- **Package Structure:** Hexagonal (Ports & Adapters) with three top-level packages per feature:
    - `domain/` — pure business logic: `model/`, `service/`, `port/` (interfaces), `exception/`
    - `application/` — use-cases: `controller/`, `service/`, `dto/`, `mapper/`, `config/`, `properties/`, `filter/`, `handler/`, `validation/` (custom Bean Validation constraints)
    - `infrastructure/` — JPA adapters: `persistent/entity/`, `persistent/repository/`, `persistent/adapter/`, `persistent/mapper/`
- **Shared code:** cross-cutting concerns live under `common/`, one module per concern, shaped like a feature: the concern first, the layers inside (`common/security/application/config/`, `common/error/domain/exception/`). Never put layers first in `common/`: one concern would then spread across every layer folder.
    - A feature may import a `common` module. A `common` module never imports a feature.
    - Create a layer folder only when its first class arrives.
    - Move code into `common` on its second real use, not in advance.

## Dependency Injection & Components
- **Constructor Injection:** Always use `@RequiredArgsConstructor`; declare all dependencies `private final`.
- **No `private static` methods in beans:** a private helper is a plain `private` method, even when it uses no field of the bean. Constants stay `private static final`.
- **Stereotypes:** `@RestController` on controllers, `@Service` on application and domain services, `@Component` on infrastructure adapters and mappers.

## Configuration
- **`application.yaml`:** Prefer YAML over `.properties` for hierarchical readability.
- **Type-Safe Properties:** Bind custom config blocks with `@ConfigurationProperties` (e.g., `SampleThresholdProperties` for threshold values). Each properties record lives in `application/properties/`, beside the `application/config/` class that enables it with `@EnableConfigurationProperties`.
- **Secrets:** Never hardcode; inject via `@Value("${...}")` from environment variables or config files. Document which keys must be overridden in production.

## Application Layer
- **Services are plain classes:** an application or domain service has no interface. Interfaces are for ports.
- **REST Design:** Design clear and consistent RESTful endpoints following the Zalando RESTful API Guidelines — binding for this repo, on both sides of the wire, per [api-design.md](../../../.claude/rules/api-design.md). Note the examples in this file and in [java-unit.md](java-unit.md) predate that rule and are not evidence of a conformant shape.
- **Swagger:** Annotate controllers with `@Tag`, operations with `@Operation`, schemas with `@Schema`. Use `springdoc-openapi-starter-webmvc-ui`.
- **DTOs:**
    - Every DTO is a record with `@Value.Builder`. Jackson reads and writes records natively, so a DTO carries no Jackson annotation. The global `snake_case` strategy names its properties.
    - Request DTOs: Bean Validation (`@NotNull`, `@Positive`, etc.) on the record components. Jackson calls the record constructor directly, so `@NotNull` is the only guard against a missing JSON property.
    - Use `@Schema` for documentation on every DTO and its components.
    - Never expose JPA entities to the API layer.
- **Validation:** Put constraints directly on controller parameters: `@Valid` on `@RequestBody`, `@Pattern`/`@Size` on path variables, `@Min`/`@Max` on query params. Spring MVC validates them itself and raises `HandlerMethodValidationException`. Never put `@Validated` on a controller class: it switches that off in favour of an AOP proxy, whose `ConstraintViolationException` ends as a `500`.
- **Error Handling:** Single `@RestControllerAdvice` that extends `ResponseEntityExceptionHandler`. Return RFC 7807 `ProblemDetail` for all errors. Override `handleMethodArgumentNotValid` and `handleHandlerMethodValidationException` to include structured field-level error lists.

## Domain Layer
- **Business Logic:** All rules live in `@Service` domain services. Domain services throw typed domain exceptions.
- **Shared exceptions first:** A missing resource throws the shared `ResourceNotFoundException("sample", id)` from `common/error/domain/exception/`. Never subclass it per feature. Create a feature exception only for a failure unique to that feature, one no shared type describes.
- **Ports:** Define repository interfaces in `domain/port/`. Infrastructure implements them; domain never imports infrastructure.
- **Models:** Domain models are records with `@Value.Builder`. They never carry Jackson annotations. Use `Instant` for timestamps, `ZoneId` for timezone, `UUID` for IDs.
- **Statelessness:** Services hold no mutable state.

## Infrastructure Layer
- **Adapters:** Implement domain port interfaces with `@Component`. Inject Spring Data JPA repositories and the `EntityMapper`.
- **JPA Entities:**
    - Annotate with `@Entity`.
    - Use `@NoArgsConstructor(access = AccessLevel.PROTECTED)` and `@Getter`. Hibernate uses the no-arg constructor.
    - Use `@Builder` with `@AllArgsConstructor(access = AccessLevel.PRIVATE)`. Code that needs a filled entity, such as a mapper test, builds it with named arguments. The private constructor exists only for the builder.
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