# Project Memory — Personal Memory Assistant AI

## 1. Project Identity

**Project:** Personal Memory Assistant AI

**Repository:** https://github.com/yashh1701/personal-memory-assistant

**Default branch:** `main`

**Current development phase:** Phase 7 — Authentication and Authorization

**Current status:** Phases 1–7 implementation work is complete. The latest reported Maven test suite passed with 19 tests, 0 failures, 0 errors, and 0 skipped tests.

**Next phase:** Phase 8 — Memory Search and Retrieval

The project is being developed incrementally. Each phase must be understood, implemented, tested, documented, and verified before proceeding.

---

## 2. Product Goal

Build an AI-powered personal memory system that allows users to:

- Store personal information.
- Retrieve stored information.
- Search memories efficiently.
- Ask natural-language questions about stored memories.
- Receive context-aware responses grounded in their own data.

The initial focus is a reliable Java backend with PostgreSQL persistence and secure user-specific memory management.

Future phases will introduce Python, FastAPI, embeddings, vector search, and LLM integration.

---

## 3. Technology Stack

| Component | Technology | Status |
|---|---|---|
| Programming language | Java 21 | Implemented |
| Backend framework | Spring Boot 4.1.x | Implemented |
| Build tool | Maven | Implemented |
| Web framework | Spring MVC | Implemented |
| Security | Spring Security | Implemented |
| Authentication | JWT | Implemented |
| Password hashing | BCrypt | Implemented |
| ORM | Hibernate | Implemented |
| Persistence | Spring Data JPA | Implemented |
| Database | PostgreSQL | Implemented |
| Request validation | Jakarta Bean Validation | Implemented |
| Testing | JUnit 5, Spring Boot Test, MockMvc | Implemented |
| AI service | Python and FastAPI | Planned |
| AI orchestration | LangChain, if useful | Planned |
| Embeddings | Embedding model | Planned |
| Vector search | PostgreSQL/pgvector under consideration | Planned |
| LLM integration | LLM provider | Planned |

The runtime logs previously showed Spring Boot 4.1.3 and Java 21.0.9. Confirm the actual configured versions from the current project files when necessary.

---

## 4. Repository Structure

Repository root:

```text
personal-memory-assistant/
│
├── backend/
│   └── java-service/
│       ├── pom.xml
│       └── src/
│           ├── main/
│           │   ├── java/com/memoryassistant/
│           │   │   ├── config/
│           │   │   │   ├── SecurityConfig.java
│           │   │   │   └── JwtAuthenticationFilter.java
│           │   │   │
│           │   │   ├── controller/
│           │   │   │   ├── MemoryController.java
│           │   │   │   └── AuthController.java
│           │   │   │
│           │   │   ├── dto/
│           │   │   │   ├── MemoryCreateRequest.java
│           │   │   │   ├── MemoryUpdateRequest.java
│           │   │   │   ├── MemoryResponse.java
│           │   │   │   ├── RegisterRequestDto.java
│           │   │   │   ├── LoginRequestDto.java
│           │   │   │   └── AuthResponseDto.java
│           │   │   │
│           │   │   ├── entity/
│           │   │   │   ├── Memory.java
│           │   │   │   └── User.java
│           │   │   │
│           │   │   ├── exception/
│           │   │   │   ├── GlobalExceptionHandler.java
│           │   │   │   └── MemoryNotFoundException.java
│           │   │   │
│           │   │   ├── repository/
│           │   │   │   ├── MemoryRepository.java
│           │   │   │   └── UserRepository.java
│           │   │   │
│           │   │   ├── service/
│           │   │   │   ├── MemoryService.java
│           │   │   │   ├── RegistrationService.java
│           │   │   │   ├── JwtService.java
│           │   │   │   ├── UserDetailsServiceImpl.java
│           │   │   │   └── CurrentUserService.java
│           │   │   │
│           │   │   └── MemoryAssistantApplication.java
│           │   │
│           │   └── resources/
│           │       └── application.properties
│           │
│           └── test/
│               └── java/com/memoryassistant/
│                   ├── MemoryAssistantApplicationTests.java
│                   ├── MemoryServiceIntegrationTest.java
│                   └── MemoryControllerIntegrationTest.java
│
├── PRD.md
├── ARCHITECTURE.md
├── DESIGN.md
├── MEMORY.md
├── RULES.md
└── TASKS.md
```

This is a reference structure based on the files reviewed during development. Check the actual repository before assuming every path or filename is unchanged.

---

## 5. Development Phases

### Phase 1 — Project Setup and Git Foundation

Status: Complete.

Work included:

- Established the project repository.
- Created the initial project structure.
- Established Git workflow.
- Created project documentation.

### Phase 2 — First Running Spring Boot Application

Status: Complete.

Work included:

- Created the Spring Boot application.
- Configured the main application class.
- Verified application startup.
- Understood Spring Boot application initialization.

### Phase 3 — Backend Web/API Foundation

Status: Complete.

Work included:

- Established the REST API foundation.
- Introduced controller and service layers.
- Introduced request and response DTOs.
- Added request validation.
- Added centralized exception handling.

### Phase 4 — Persistence and Database Foundation

Status: Complete.

Work included:

- Configured PostgreSQL.
- Added Spring Data JPA and Hibernate.
- Configured database connectivity.
- Verified application startup with PostgreSQL.

### Phase 5 — JPA and Database Modeling

Status: Complete.

Work included:

- Created the `Memory` entity.
- Mapped the entity to the database.
- Configured primary key generation.
- Added creation and update timestamps.
- Created `MemoryRepository`.
- Implemented initial persistence operations.
- Added integration tests.
- Configured `spring.jpa.open-in-view=false`.

### Phase 6 — Memory REST API

Status: Complete.

Implemented CRUD endpoints:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/memories` | Create memory |
| GET | `/api/memories/{id}` | Retrieve memory by ID |
| GET | `/api/memories` | Retrieve all memories |
| PUT | `/api/memories/{id}` | Update memory |
| DELETE | `/api/memories/{id}` | Delete memory |

Work included:

- Dedicated request and response DTOs.
- Request validation.
- Service-layer business logic.
- Centralized exception handling.
- HTTP status code handling.
- Integration testing.

### Phase 7 — Authentication and Authorization

Status: Implementation complete; existing automated tests passed.

Implemented:

- Spring Security dependency and configuration.
- BCrypt password hashing.
- AuthenticationManager configuration.
- User entity and UserRepository.
- UserDetailsService implementation.
- User registration.
- Username/password login.
- JWT generation.
- JWT validation.
- JWT authentication filter.
- SecurityContext authentication.
- Stateless session management.
- Protected memory endpoints.
- Authenticated user identification.
- User-specific memory ownership.
- Cross-user memory access protection.

#### User Entity

Current design:

- `id`
- `username`
- `email`
- `password`

Username and email are unique and non-null.

Passwords are stored as BCrypt hashes.

#### Memory Entity

The `Memory` entity contains a mandatory relationship to `User`:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;
```

#### Registration API

`POST /api/auth/register`

The registration flow:

1. Accept registration details.
2. Validate username, email, and password.
3. Check for existing username and email.
4. Encode the password with BCrypt.
5. Save the user.

Registration currently returns HTTP 201 on success.

#### Login API

`POST /api/auth/login`

The login flow:

1. Accept username and password.
2. Authenticate using AuthenticationManager.
3. Load the user through UserDetailsService.
4. Verify the password.
5. Generate a JWT.
6. Return the token to the client.

#### JWT Configuration

Current properties:

```properties
jwt.secret=${JWT_SECRET}
jwt.expiration=900000
```

The expiration is 15 minutes.

The signing secret is supplied through an environment variable. Never commit or share the actual secret.

#### Stateless Security

Security configuration uses:

```java
.sessionManagement(session ->
    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
)
```

The client sends a bearer token with each protected request.

The server does not rely on an HTTP session to persist authentication.

#### Memory Ownership

The authenticated user is obtained through `CurrentUserService`.

The client does not provide the owner ID.

Repository methods include:

```java
Optional<Memory> findByIdAndUser(Long id, User user);

List<Memory> findAllByUser(User user);
```

These ownership checks prevent one user from accessing another user's memories by changing the memory ID.

#### Latest Test Result

The latest test output shared by the user:

```text
Tests run: 19
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

The suite includes:

- Application context test.
- Memory service integration tests.
- Memory controller integration tests.
- CRUD behavior.
- Authentication-required endpoint behavior.
- User-specific memory access.
- Cross-user read, update, and delete protection.

Important: Dedicated registration and login tests are still recommended. Passing the current 19 tests does not establish that every authentication scenario has been tested.

---

## 6. Important Technical Decisions

### 6.1 Layered Architecture

The project uses controller, service, repository, entity, DTO, configuration, and exception layers.

The goal is separation of concerns and maintainability.

### 6.2 PostgreSQL

PostgreSQL is the relational source of truth for users and memories.

### 6.3 DTOs

DTOs define the API contract and keep database entities separate from external requests and responses.

### 6.4 JWT Authentication

JWT bearer authentication was selected for the API.

The token is signed and validated by the backend.

The payload is encoded, not encrypted. Never include passwords or secrets in JWT claims.

### 6.5 User-Specific Data Access

Memory ownership is derived from the authenticated user.

All memory access operations must enforce ownership.

### 6.6 No Premature AI Integration

AI components will be introduced only after the core memory search and retrieval foundation is designed and implemented.

---

## 7. Current Configuration

The application uses externalized configuration.

Current known configuration:

```properties
spring.application.name=memory-assistant

spring.datasource.url=jdbc:postgresql://localhost:5432/memory_assistant
spring.datasource.username=postgres
spring.datasource.password=${POSTGRES_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

jwt.secret=${JWT_SECRET}
jwt.expiration=900000
```

Important:

- Do not commit database passwords.
- Do not commit JWT secrets.
- Keep local environment variables outside Git.
- Use versioned migrations such as Flyway or Liquibase before production deployment instead of relying on Hibernate schema updates.

---

## 8. Known Limitations and Follow-up Improvements

The following items are not blockers for beginning basic search design, but should be considered in future hardening work.

### Authentication and Security

- Add dedicated registration and login integration tests.
- Return consistent HTTP 401 and 403 responses.
- Add custom exception handling for duplicate usernames and emails.
- Consider HTTP 409 Conflict for duplicate registration.
- Normalize usernames and email addresses.
- Review invalid and expired JWT handling.
- Evaluate refresh tokens only if required.
- Plan token revocation and signing-key rotation for production.

### Database

- Introduce Flyway or Liquibase.
- Review indexes based on actual query requirements.
- Define backup and recovery strategy.

### API

- Introduce search API.
- Add pagination and sorting.
- Standardize API error responses.
- Add API documentation.

### Production Readiness

- Add observability and health checks.
- Review rate limiting.
- Review deployment configuration.
- Define privacy, retention, and deletion policies.

Do not implement all these improvements immediately. Prioritize them according to the phase requirements.

---

## 9. Next Development Phase

### Phase 8 — Memory Search and Retrieval

Goal:

Allow authenticated users to search their own stored memories efficiently.

Initial scope:

1. Identify memory search use cases.
2. Define functional and non-functional search requirements.
3. Understand keyword-based search.
4. Evaluate PostgreSQL search capabilities.
5. Design the search API.
6. Implement repository queries.
7. Add pagination and sorting.
8. Test search accuracy and user ownership.

Potential search approaches:

- Exact matching.
- Case-insensitive matching.
- Partial keyword matching.
- PostgreSQL full-text search.
- Future semantic search using embeddings.

Do not introduce vector search or an LLM before establishing the requirements and evaluating simpler PostgreSQL search approaches.

---

## 10. Learning and Development Rules

The project must be developed using the following process:

**PHASE → STEP → UNDERSTAND → IMPLEMENT → VERIFY → CHECKPOINT → STOP**

For each meaningful step:

1. Explain the concept.
2. Explain why it is needed.
3. Explain how it works.
4. Explain important internals.
5. Compare alternatives and trade-offs.
6. Discuss production considerations.
7. Show a small example.
8. Let the developer implement.
9. Review the implementation.
10. Test and verify.
11. Give a checkpoint.
12. Stop and wait.

Do not jump ahead without the user's confirmation.

Prefer small changes over large code dumps.

Inspect existing repository files before making significant changes.

Keep documentation synchronized with the actual code.

---

## 11. Instructions for Continuing in a New Chat

When continuing this project in a new conversation:

1. Read `PRD.md`.
2. Read `ARCHITECTURE.md`.
3. Read `DESIGN.md`.
4. Read `MEMORY.md`.
5. Read `RULES.md`.
6. Read `TASKS.md`.
7. Inspect the current GitHub repository before making assumptions about the code.
8. Confirm the latest branch and commit state.
9. Continue from the current phase and task.
10. Do not repeat completed phases unless a verification issue requires it.

The next intended activity is:

**Phase 8 — Step 1: Define Memory Search Requirements and Use Cases.**

Start with requirements and design, not code.

---

## 12. Source of Truth

Use the following priority when checking project state:

1. Current source code in the Git repository.
2. Latest verified test output.
3. Current `TASKS.md`.
4. Current `DESIGN.md` and `ARCHITECTURE.md`.
5. This `MEMORY.md` document.

If documentation and implementation disagree, investigate and correct the documentation rather than assuming the implementation is wrong.

Do not claim that a feature is implemented merely because it appears in a roadmap.