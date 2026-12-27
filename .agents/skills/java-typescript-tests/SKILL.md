---
name: java-typescript-tests
description: >-
  Writes or enhances strictly type-safe unit and integration tests for Java and TypeScript
  projects following the Arrange-Act-Assert (AAA) pattern. Use this skill when adding unit
  tests covering happy and edge cases (including validation and serialization behavior or
  establishing a baseline before refactors/upgrades), improving existing tests only when
  incorrect or deficient, adding feature-flow integration tests (e.g. login across
  controller and service), or reducing hardcoded test values with argument matchers.
---

# Java & TypeScript Unit & Integration Tests

This skill guides adding and enhancing tests in **Java** and **TypeScript** codebases with
strict type safety, clear **Arrange–Act–Assert (AAA)** structure, argument matchers to avoid
brittle hardcoded values, and minimal disruption to existing passing tests.

## Core Rules

1. **Preserve valid existing tests**: Do **not** modify an existing unit test unless it is
   **incorrect** (broken, flaky, wrong assertion, wrong behavior) or clearly **needs
   improvement** (missing critical type safety, broken AAA structure, invalid mocking, or
   false-positive assertion). Leave valid existing test cases untouched.
2. **Cover both happy and edge cases in unit tests**: For every target class, function,
   service, or controller, add or enhance unit tests covering:
   - **Core behavior & happy path(s)**: standard valid inputs and expected outputs/side effects.
   - **Validation & serialization behavior**: request/input validation rules, DTO/JSON
     serialization and deserialization quirks (where applicable).
   - **Edge & failure cases**: null/undefined/empty values, boundary values, missing records,
     duplicate/conflict states, invalid arguments, unauthorized/forbidden access, and
     downstream exceptions.
   - **Baseline before major changes**: when preparing for a major refactor or framework
     upgrade, run the test suite first to establish a passing baseline safety net.
3. **Add 1–2 feature-flow integration tests**: After writing unit tests for a feature's
   units (e.g., service and controller), add **at least 1–2 integration tests** that exercise
   the real feature flow end-to-end across layers (e.g., **login**: request → controller →
   service → repository/security → response). Prefer testing both a successful flow and a
   key failure flow when adding two tests.
4. **Strictly type-safe**:
   - **Java**: No raw types, no unchecked casts, explicit generic parameters, proper
     nullability handling (e.g., JSpecify/NullAway-clean where configured), and typed
     `ArgumentCaptor<T>` / `MockedStatic<T>` when needed.
   - **TypeScript**: No `any`, no unsafe `as unknown as ...` shortcuts unless unavoidable and
     documented, explicit types on mock factories/fixtures, and typed helpers such as
     `vi.mocked(...)` / `jest.Mocked<T>`.
5. **Follow Arrange–Act–Assert (AAA)**:
   - Structure every test with three distinct sections (`// Arrange`, `// Act`, `// Assert`).
   - Keep **one** clear action in `Act` per test (avoid interleaving multiple acts and asserts).
   - Separate sections cleanly for readability.
6. **Use argument matchers when available**:
   - Prefer typed argument matchers over duplicated hardcoded literals when stubbing or
     verifying interactions, keeping assertions specific enough to catch real regressions.
   - **Java (Mockito)**: `any(Class.class)`, `anyString()`, `anyLong()`, `eq(...)`,
     `argThat(...)`, `isA(...)`.
   - **TypeScript (Vitest / Jest)**: `expect.any(...)`, `expect.objectContaining(...)`,
     `expect.arrayContaining(...)`, `expect.stringContaining(...)`, `expect.stringMatching(...)`.
   - Do not weaken assertions to meaningless checks (e.g., use `argThat` or
     `expect.objectContaining` instead of bare `any()` when a field value actually matters).

## Workflow

### 1. Inspect the Project First

Before writing tests, inspect the repository to match its conventions:

- **Language & tooling**:
  - **Java**: build tool (`build.gradle` / `pom.xml`), JUnit version (5), mocking library
    (Mockito), assertion library (AssertJ / JUnit Assertions), Spring Boot test slices/annotations
    (`@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest`, `MockMvc`, Testcontainers, etc.).
  - **TypeScript**: package manager, test runner (`vitest` / `jest`), strictness in
    `tsconfig.json`, testing utilities (`@testing-library/*`, `supertest`, MSW, etc.), and
    existing test file naming/location (`*.test.ts`, `*.spec.ts`, `__tests__/`, etc.).
- **Existing tests**: Read the existing test files for the target feature to see what is
  already covered, check which existing tests are valid (leave untouched) vs. incorrect or
  needing improvement (note the reason before editing), and reuse existing test fixtures/helpers.

### 2. Plan Tests Before Coding

List briefly what you will add/change:
- Which existing unit tests (if any) are **incorrect or need improvement** and why.
- New **unit test cases** (happy + edge cases) per unit (e.g., service, controller, util).
- The **1–2 integration test flows** covering the feature end-to-end.

### 3. Write or Enhance Unit Tests

Follow the language-specific conventions below. Keep tests deterministic, isolated from
external networks/databases, and fast.

### 4. Write 1–2 Feature-Flow Integration Tests

Connect the real components of the feature together (controller + service + persistence or
framework pipeline), mocking only true external boundaries (e.g., third-party HTTP APIs,
SMTP, payment gateways) when appropriate. Verify the real status code, response body, and
relevant state changes.

### 5. Verify

Run the targeted tests, full relevant suite, and type-check/compile:

- **Java**:
  - Gradle: `./gradlew test --tests "<TestClass>"` and `./gradlew check` (or `./gradlew test`)
  - Maven: `./mvnw test -Dtest=<TestClass>`
- **TypeScript**:
  - Type check: `npx tsc --noEmit` (or project `typecheck` script)
  - Tests: `<pkg-manager> test` / `npx vitest run <file>` / `npx jest <file>`

Confirm every test passes with no type errors or compiler warnings introduced.

## Java Conventions

### Unit Test Example (JUnit 5 + Mockito + AssertJ)

```java
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private TokenService tokenService;

  @InjectMocks
  private AuthService authService;

  @Test
  void login_validCredentials_returnsToken() {
    // Arrange
    User user = new User(1L, "user@example.com", "hashed-password");
    LoginRequest request = new LoginRequest("user@example.com", "plain-password");
    when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
    when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
    when(tokenService.issueToken(any(User.class))).thenReturn("jwt-token");

    // Act
    LoginResponse response = authService.login(request);

    // Assert
    assertThat(response.token()).isEqualTo("jwt-token");
    verify(passwordEncoder).matches(eq(request.password()), eq(user.getPasswordHash()));
    verify(tokenService).issueToken(argThat(u -> u.getEmail().equals(request.email())));
  }

  @Test
  void login_invalidPassword_throwsUnauthorizedException() {
    // Arrange
    User user = new User(1L, "user@example.com", "hashed-password");
    LoginRequest request = new LoginRequest("user@example.com", "wrong-password");
    when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
    when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

    // Act
    Throwable thrown = catchThrowable(() -> authService.login(request));

    // Assert
    assertThat(thrown).isInstanceOf(InvalidCredentialsException.class);
    verify(tokenService, never()).issueToken(any(User.class));
  }
}
```

### Integration Test Example (Spring Boot + MockMvc)

```java
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthFlowIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void loginFlow_registeredUser_returnsOkWithToken() throws Exception {
    // Arrange
    String email = "alice@example.com";
    String rawPassword = "strong-password";
    userRepository.save(new User(null, email, passwordEncoder.encode(rawPassword)));
    String payload = """
        {"email":"%s","password":"%s"}
        """.formatted(email, rawPassword);

    // Act
    ResultActions result = mockMvc.perform(
        post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(payload)
    );

    // Assert
    result.andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty());
  }
}
```

## TypeScript Conventions

### Unit Test Example (Vitest / Jest)

```ts
import { describe, expect, it, vi, type Mocked } from 'vitest';
import { AuthService } from './auth.service';
import type { UserRepository, PasswordHasher, TokenIssuer, User } from './auth.types';

describe('AuthService', () => {
  const createSut = () => {
    const userRepository: Mocked<UserRepository> = {
      findByEmail: vi.fn(),
    };
    const passwordHasher: Mocked<PasswordHasher> = {
      verify: vi.fn(),
    };
    const tokenIssuer: Mocked<TokenIssuer> = {
      issue: vi.fn(),
    };
    const service = new AuthService(userRepository, passwordHasher, tokenIssuer);
    return { service, userRepository, passwordHasher, tokenIssuer };
  };

  it('returns an access token for valid credentials', async () => {
    // Arrange
    const { service, userRepository, passwordHasher, tokenIssuer } = createSut();
    const user: User = { id: 'u-1', email: 'user@example.com', passwordHash: 'hashed' };
    userRepository.findByEmail.mockResolvedValue(user);
    passwordHasher.verify.mockResolvedValue(true);
    tokenIssuer.issue.mockReturnValue('jwt-token');

    // Act
    const result = await service.login({ email: user.email, password: 'secret' });

    // Assert
    expect(result).toEqual(expect.objectContaining({ token: expect.any(String) }));
    expect(passwordHasher.verify).toHaveBeenCalledWith(expect.any(String), user.passwordHash);
    expect(tokenIssuer.issue).toHaveBeenCalledWith(expect.objectContaining({ id: user.id }));
  });

  it('throws UnauthorizedError when password verification fails', async () => {
    // Arrange
    const { service, userRepository, passwordHasher, tokenIssuer } = createSut();
    const user: User = { id: 'u-1', email: 'user@example.com', passwordHash: 'hashed' };
    userRepository.findByEmail.mockResolvedValue(user);
    passwordHasher.verify.mockResolvedValue(false);

    // Act
    const act = () => service.login({ email: user.email, password: 'wrong' });

    // Assert
    await expect(act()).rejects.toThrow('Invalid credentials');
    expect(tokenIssuer.issue).not.toHaveBeenCalled();
  });
});
```

### Integration Test Example (HTTP Flow)

```ts
import request from 'supertest';
import { describe, expect, it } from 'vitest';
import { createTestApp } from '../test/create-test-app';

describe('Auth login flow (integration)', () => {
  it('authenticates a registered user and returns a token', async () => {
    // Arrange
    const { app, seedUser } = await createTestApp();
    const credentials = { email: 'alice@example.com', password: 'strong-password' };
    await seedUser(credentials);

    // Act
    const response = await request(app).post('/api/auth/login').send(credentials);

    // Assert
    expect(response.status).toBe(200);
    expect(response.body).toEqual(expect.objectContaining({ token: expect.any(String) }));
  });
});
```

## Quick Do / Don't Checklist

| Do | Don't |
| :--- | :--- |
| Leave valid existing unit tests untouched | Rewrite or restyle passing tests that are already correct |
| Modify an existing test only when fixing a bug or real deficiency | Silently change assertions just to make a broken change pass |
| Test both happy paths and edge/error cases | Write only a single happy-path unit test |
| Add at least 1–2 feature-flow integration tests | Rely solely on mocked unit tests for critical features like login |
| Keep strict types (`Mocked<T>`, `ArgumentCaptor<T>`, generics) | Use `any`, raw types, or unsafe casts |
| Use clear `Arrange` / `Act` / `Assert` sections | Mix multiple acts and assertions in one test |
| Use argument matchers (`any(T.class)`, `argThat`, `expect.objectContaining`) | Hardcode brittle unrelated values everywhere or use bare `any()` that hides bugs |
