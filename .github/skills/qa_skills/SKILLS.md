# Spring Boot Unit Testing Standards

## Frameworks & Annotations
- Use **JUnit 5** (`org.junit.jupiter.api.Test`) and **Mockito** (`@ExtendWith(MockitoExtension.class)`).
- Do NOT load the full Spring application context (`@SpringBootTest`) for unit tests.
- For REST Controllers, use `@WebMvcTest` with `MockMvc` and `@MockitoBean` (Spring Boot 3.4+) or `@MockBean`.

## Guardrails
- **Read-Only Source Code:** NEVER modify files in `src/main/java`. Only create or edit files in `src/test/java`.
- **Verification Loop:** After writing a test file, run `mvn test -Dtest=<TestClassName>` (or `./gradlew test --tests <TestClassName>`) via the terminal tool.
- **Self-Correction:** If compilation or assertions fail, inspect the stack trace and fix the test setup—not the business logic.
