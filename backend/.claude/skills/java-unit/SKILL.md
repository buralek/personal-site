---
name: java-unit
description: >
  Write JUnit 5 unit tests for this Spring Boot hexagonal-architecture backend.
  Use this skill whenever the user asks to add tests, write a test class, cover a
  controller/service/repository with tests, or check what tests are missing. Trigger
  even when the user says things like "test this", "add coverage", or "write tests
  for X" without mentioning JUnit explicitly.
---

# Writing JUnit 5 Tests

This skill must respect and follow all conventions defined in
[rules/java-unit.md](../../rules/java-unit.md) (naming, test patterns, assertions, mocking rules,
organization). That rule is the source of truth for *what* good tests look like;
this skill describes the *procedure* to follow when asked to write them.

## Procedure

1. **Identify what to test.** Read the class(es) the user pointed at (or find them
   if not specified). Note which layer each belongs to:
   - `application/controller/` → `@WebMvcTest`
   - `application/service/` or `domain/service/` → `@ExtendWith(MockitoExtension.class)`
   - `infrastructure/persistent/adapter/` → `@DataJpaTest`

2. **Find or create the test class.** Mirror the main source path under
   `src/test/java/`. If the test class already exists, add to it; don't create a
   duplicate.

3. **List the scenarios to cover before writing code.** For each public method,
   identify: the happy path, expected error cases (exceptions, 4xx responses), and
   any edge cases (empty input, boundary values). Confirm with the user if unsure.

4. **Write the tests.** One method per scenario. Apply naming, display names,
   AAA structure, and assertion style from the `java-junit` rule.

5. **Run the tests and confirm they pass.**
   ```bash
   mvn test -Dtest=ClassName
   ```
   Fix any failures before reporting done.

6. **Report back.** List the test methods added and note any scenarios deliberately
   left out with a reason (e.g., "skipped auth edge cases — covered in integration
   tests").