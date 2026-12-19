---
name: java-junit
description: 'Get best practices for JUnit 5 unit testing, including data-driven tests'
---

# JUnit 5+ Best Practices
Your goal is to help me write effective unit tests with JUnit 5, covering both standard and data-driven testing approaches.

## Project Setup
- Test source lives in `src/test/java`; test resources (including `application.yaml`) in `src/test/resources`.
- Test `application.yaml` should disable SQL init (`spring.sql.init.mode: never`) and use a distinct JWT secret.
- Dependencies: `spring-boot-starter-test` (includes JUnit 5, Mockito, AssertJ, MockMvc), `spring-security-test`.
- Run all tests: `mvn test`. Single class: `mvn test -Dtest=ClassName`. Single method: `mvn test -Dtest=ClassName#method`.

## Test Naming Conventions
- Class name: `<SubjectClass>Test` (e.g., `SampleControllerTest`).
- Method name: `<methodUnderTest><sequenceNumber>` (e.g., `createSample1`, `findPage3`).
- Always add `@DisplayName("WHEN <condition>, THEN <expected outcome>")` to every test method.
- Follow **Arrange-Act-Assert (AAA)**: set up data, invoke the method, assert the result.

## Test Structure Patterns

### Controller Tests — `@WebMvcTest`
Use for isolated controller-layer testing without starting a full application context.

```java
@WebMvcTest(SampleController.class)
class SampleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean                          
    private SampleApplicationService sampleApplicationService;

    @Test
    @DisplayName("WHEN calling createSample with a valid request, THEN the created sample is returned with 201")
    void createSample1() throws Exception {
        when(sampleApplicationService.createSample(any())).thenReturn(buildSampleResponse());

        mockMvc.perform(post("/api/v1/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))
                .andExpect(status().isCreated())
                .andExpect(content().json(expectedResponseJson()));
    }

    @Test
    @DisplayName("WHEN the sample is not found, THEN 404 is returned")
    void getSampleById2() throws Exception {
        when(sampleApplicationService.getSampleById(SAMPLE_ID))
                .thenThrow(new ResourceNotFoundException("sample", SAMPLE_ID.toString()));

        mockMvc.perform(get("/api/v1/samples/{id}", SAMPLE_ID))
                .andExpect(status().isNotFound());
    }
}
```

**Key points:**
- `@MockitoBean` (Spring Boot 4) mocks Spring beans in the context.
- Import `static org.springframework.test.web.servlet.MockMvcBuilders.*` and `MockMvcResultMatchers.*`.
- Test both happy-path (2xx) and error cases (4xx, 5xx).
- Validate HTTP status codes and response body JSON.

### Service Unit Tests — `@ExtendWith(MockitoExtension.class)`
Use for pure unit tests with no Spring context.

```java
@ExtendWith(MockitoExtension.class)
class SampleApplicationServiceImplTest {

    @Mock
    private SampleDomainService sampleDomainService;

    @Mock
    private SampleMapper sampleMapper;

    @InjectMocks
    private SampleApplicationServiceImpl sampleApplicationService;

    @Test
    @DisplayName("WHEN calling getSampleById, THEN domain sample is mapped and returned")
    void getSampleById1() {
        Sample sample = buildSample();
        SampleResponse response = buildSampleResponse();

        when(sampleDomainService.findById(SAMPLE_ID)).thenReturn(sample);
        when(sampleMapper.toSampleResponse(sample)).thenReturn(response);

        SampleResponse result = sampleApplicationService.getSampleById(SAMPLE_ID);

        assertThat(result).isEqualTo(response);
        verify(sampleMapper).toSampleResponse(sample);
    }
}
```

**Key points:**
- `@Mock` creates Mockito mocks; `@InjectMocks` injects them into the class under test.
- Use `verify()` to assert that collaborator methods were called with the expected arguments.
- Use AssertJ (`assertThat(...).isEqualTo(...)`) instead of JUnit `assertEquals`.

### Repository Adapter Tests — `@DataJpaTest`
Use for testing the persistence adapter against a real in-memory H2 database.

```java
@DataJpaTest
@Import({SamplePersistentRepository.class, EntityMapper.class})
class SamplePersistentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SamplePersistentRepository samplePersistentRepository;

    @Test
    @DisplayName("WHEN calling findPage with a cursor, THEN only samples after the cursor are returned")
    void findPage2() {
        SampleEntity s1 = persistSampleAt(Instant.ofEpochSecond(1_000_000));
        persistSampleAt(Instant.ofEpochSecond(2_000_000));

        List<Sample> result = samplePersistentRepository
                .findPage(null, s1.getTimestamp(), s1.getId(), 10);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getTimestamp())
                .isEqualTo(Instant.ofEpochSecond(2_000_000));
    }
}
```

**Key points:**
- `@DataJpaTest` starts only the JPA slice (no full context, no security).
- `@Import` explicitly registers non-repository beans needed by the adapter.
- Use `TestEntityManager` to persist test fixtures and `flush()` to synchronize.
- Test pagination cursors, location filtering, and entity↔domain model mapping.

## Assertions
- Prefer **AssertJ** (`assertThat(result).isEqualTo(...)`, `.hasSize(...)`, `.isNotNull()`, `.containsExactly(...)`).
- Use `assertThrows` when verifying exceptions from domain services.
- Use `assertAll` only when checking multiple unrelated fields in a single object.

## Mocking Guidelines
- Use Mockito for mocking dependencies (`@Mock` in unit tests, `@MockitoBean` in `@WebMvcTest`).
- **Never mock the persistence adapter** in `@DataJpaTest` — the point is to test real DB behavior.
- Use interfaces to facilitate mocking.

## Test Organization
- Group tests by package mirroring the main source tree (e.g., `application/controller/`, `application/service/`, `infrastructure/persistent/adapter/`).
- Use `@Nested` inner classes to group related scenarios within a single test class when the test class grows large.
- Use `@Disabled("reason")` to skip tests temporarily; never leave them skipped without a reason.
- Use `@Tag` to categorize (`unit`, `integration`) if you want selective test execution.