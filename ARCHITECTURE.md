# System Architecture — Personal Memory Assistant AI

## 1. Purpose

This document describes the architecture of the Personal Memory Assistant AI project.

The system is designed to securely store, manage, search, and retrieve personal memories using natural language.

The architecture is being developed incrementally. The current implementation focuses on the Java backend, authentication, authorization, and relational persistence.

Future phases will introduce AI-powered retrieval using Python, embeddings, vector search, and LLM integration.

---

## 2. Current Architecture Status

| Component | Status |
|---|---|
| Java Spring Boot backend | Implemented |
| REST API foundation | Implemented |
| PostgreSQL database | Implemented |
| JPA entity and repository layer | Implemented |
| Memory CRUD APIs | Implemented |
| User registration | Implemented |
| User login | Implemented |
| BCrypt password hashing | Implemented |
| JWT authentication | Implemented |
| Stateless security | Implemented |
| User-specific memory authorization | Implemented |
| Keyword-based memory search | Planned |
| Advanced PostgreSQL search | Planned |
| Python AI service | Planned |
| Embedding generation | Planned |
| Vector search | Planned |
| LLM-based retrieval | Planned |

---

## 3. Architecture Principles

The project follows these principles:

1. **Separation of concerns:** Each layer has a clearly defined responsibility.
2. **Security first:** User data must only be accessible to its owner.
3. **API-driven design:** Backend functionality is exposed through REST APIs.
4. **Maintainability:** Business logic is separated from controllers and persistence.
5. **Incremental development:** Add complexity only when requirements justify it.
6. **Scalability:** Keep the architecture ready for future AI-service integration.
7. **Data ownership:** Every memory belongs to an authenticated user.
8. **Testability:** Important business and security behavior must be testable.

---

## 4. Current High-Level Architecture

```text
                 Client Application
                         |
                         |
                    HTTPS / REST
                         |
                         v
              Spring Boot Java Backend
                         |
              Spring Security Filter Chain
                         |
                JWT Authentication
                         |
                         v
                  REST Controllers
                         |
                         v
                    Services
                         |
                         v
                   Repositories
                         |
                         v
                     Hibernate
                         |
                         v
                    PostgreSQL
                    /        \
                 Users      Memories
```

The client communicates with the Java backend through REST APIs.

Spring Security validates authentication before protected requests reach the application controllers.

The service layer performs business operations, while repositories handle database access.

PostgreSQL stores user accounts and memories.

---

## 5. Backend Architecture

The Java backend follows a layered architecture.

### 5.1 Controller Layer

**Responsibility:**

- Receive HTTP requests.
- Validate incoming request DTOs.
- Call service-layer methods.
- Return appropriate HTTP responses.

Current controllers:

- `AuthController`
- `MemoryController`

Controllers should not contain database queries or complex business logic.

### 5.2 Service Layer

**Responsibility:**

- Implement business rules.
- Coordinate repository operations.
- Enforce application-level behavior.
- Work with the authenticated user's identity.

Important services:

- `MemoryService`
- `RegistrationService`
- `JwtService`
- `CurrentUserService`
- `UserDetailsServiceImpl`

The service layer is independent of HTTP response formatting wherever practical.

### 5.3 Repository Layer

**Responsibility:**

- Perform database operations.
- Retrieve entities.
- Apply user-specific query conditions.

Current repositories:

- `MemoryRepository`
- `UserRepository`

Spring Data JPA provides repository implementations at runtime.

### 5.4 Entity Layer

Entities represent persisted database objects.

Current entities:

- `User`
- `Memory`

Hibernate maps these entities to PostgreSQL tables.

### 5.5 DTO Layer

DTOs define the API request and response structures.

Examples:

- `RegisterRequestDto`
- `LoginRequestDto`
- `AuthResponseDto`
- Memory request and response DTOs.

DTOs prevent direct exposure of persistence entities through API endpoints.

### 5.6 Configuration Layer

Configuration classes define application-wide behavior.

Important configuration:

- `SecurityConfig`
- `JwtAuthenticationFilter`

### 5.7 Exception Layer

Centralized exception handling provides consistent API error responses.

Current examples include:

- `GlobalExceptionHandler`
- `MemoryNotFoundException`

---

## 6. Authentication Architecture

The application uses JWT bearer authentication with Spring Security.

### 6.1 Registration Flow

```text
Client
  |
  | POST /api/auth/register
  v
AuthController
  |
  v
RegistrationService
  |
  |-- Validate username, email, password
  |
  |-- Check existing username/email
  |
  |-- Encode password using BCrypt
  |
  v
UserRepository
  |
  v
PostgreSQL
  |
  v
Registration Success
```

The password is never stored as plain text.

The database stores the BCrypt-encoded password.

### 6.2 Login Flow

```text
Client
  |
  | POST /api/auth/login
  v
AuthController
  |
  v
AuthenticationManager
  |
  v
UserDetailsService
  |
  v
UserRepository
  |
  v
Password Verification
  |
  v
JwtService
  |
  v
JWT Generation
  |
  v
Client receives access token
```

The client uses the returned JWT for subsequent protected API requests.

### 6.3 JWT Request Authentication Flow

```text
Client
  |
  | Authorization: Bearer <JWT>
  v
Spring Security Filter Chain
  |
  v
JwtAuthenticationFilter
  |
  |-- Extract token
  |-- Validate token signature and expiry
  |-- Extract username
  |-- Load user details
  |-- Set SecurityContext
  |
  v
Authorization Check
  |
  v
Controller
```

If authentication is missing or invalid, access to protected endpoints is denied by Spring Security.

The application uses stateless session management. Authentication is reconstructed from the bearer token for each request.

---

## 7. Authorization and Memory Ownership

Authentication answers:

**Who is making the request?**

Authorization answers:

**Is this user allowed to access the requested resource?**

The application must enforce both.

Every memory is associated with a user through a mandatory many-to-one relationship.

```text
User
 |
 | One user can have multiple memories
 |
 +---------- Memory 1
 |
 +---------- Memory 2
 |
 +---------- Memory 3
```

The authenticated user's identity is obtained from the Spring Security context through `CurrentUserService`.

The application does not trust a user ID supplied by the client to establish memory ownership.

### Ownership-aware repository operations

```java
Optional<Memory> findByIdAndUser(Long id, User user);

List<Memory> findAllByUser(User user);
```

These queries ensure that memory retrieval, updating, and deletion are restricted to the authenticated owner.

This helps prevent Broken Object Level Authorization (BOLA), also commonly associated with IDOR-style vulnerabilities.

---

## 8. Database Architecture

The current database is PostgreSQL.

### 8.1 User Table

The user entity contains:

| Field | Purpose |
|---|---|
| id | Primary key |
| username | Unique login identifier |
| email | Unique email address |
| password | BCrypt-encoded password |

### 8.2 Memory Table

The memory entity contains:

| Field | Purpose |
|---|---|
| id | Primary key |
| title | Memory title |
| content | Memory content |
| created_at | Creation timestamp |
| updated_at | Last update timestamp |
| user_id | Foreign key to the owning user |

### 8.3 Relationship

```text
users
-----
id (PK)
username
email
password

       1
       |
       |
       | Many-to-One relationship
       |
       *
memories
--------
id (PK)
title
content
created_at
updated_at
user_id (FK)
```

The `user_id` foreign key establishes memory ownership.

### 8.4 Persistence Flow

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
Spring Data JPA
    |
    v
Hibernate
    |
    v
PostgreSQL
```

Hibernate handles entity-to-table mapping and SQL generation.

For production database schema management, introduce Flyway or Liquibase rather than relying on automatic schema updates.

---

## 9. Current REST API Architecture

### Authentication APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and receive JWT |

### Memory APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/memories` | Create a memory |
| GET | `/api/memories/{id}` | Retrieve one memory |
| GET | `/api/memories` | Retrieve the authenticated user's memories |
| PUT | `/api/memories/{id}` | Update an owned memory |
| DELETE | `/api/memories/{id}` | Delete an owned memory |

Memory endpoints require authentication.

Authentication endpoints are publicly accessible so users can register and log in.

---

## 10. Security Architecture

Current security measures include:

- BCrypt password hashing.
- JWT-based authentication.
- Token signature and expiry validation.
- Stateless session management.
- Protected memory endpoints.
- User-specific repository queries.
- Server-derived memory ownership.
- Externalized database credentials and JWT secret.

CSRF protection is currently disabled for the bearer-token API design. This decision depends on how credentials are transported. If authentication later moves to automatically attached cookies, CSRF protection must be reconsidered.

CORS configuration, rate limiting, security headers, refresh-token handling, key rotation, and production-grade authentication error handling require further review before production deployment.

---

## 11. Future Search and Retrieval Architecture

The next phase introduces memory search.

The first implementation should evaluate PostgreSQL-based search before introducing semantic retrieval.

Potential flow:

```text
Client
  |
  | Search request
  v
MemoryController
  |
  v
MemoryService
  |
  v
MemoryRepository
  |
  v
PostgreSQL Search
  |
  v
Filtered Memory Results
  |
  v
Client
```

Search must always be scoped to the authenticated user.

Potential search approaches:

- Exact matching.
- Case-insensitive matching.
- Partial keyword matching.
- PostgreSQL full-text search.

The final choice should follow requirements and testing rather than introducing unnecessary complexity.

---

## 12. Future AI Architecture

AI capabilities will be added in later phases.

The planned direction is:

```text
                 Client Application
                         |
                         v
                Java Spring Boot API
                         |
                 Authentication
                         |
                  Memory Service
                         |
                         v
                 Python AI Service
                         |
              Embedding Generation
                         |
                         v
                Vector Search Layer
                         |
                         v
                   PostgreSQL
                         |
                         v
                  Retrieved Context
                         |
                         v
                       LLM
                         |
                         v
                 Generated Response
                         |
                         v
                       Client
```

This is a conceptual future architecture, not the current implementation.

### 12.1 Java Backend

Responsibilities:

- User authentication and authorization.
- Memory CRUD operations.
- User and memory data ownership.
- API entry point.
- Coordination with the AI service.

### 12.2 Python AI Service

Planned responsibilities:

- Embedding generation.
- Semantic retrieval.
- Retrieval orchestration.
- LLM integration.
- AI-specific processing.

FastAPI is the planned framework.

### 12.3 Embedding Layer

Embeddings represent text as numerical vectors.

They enable similarity-based retrieval instead of relying only on exact keyword matching.

### 12.4 Vector Search

Vector search will help identify memories that are semantically related to a user's query.

PostgreSQL with pgvector is under consideration. The final decision will depend on requirements and evaluation.

### 12.5 LLM Layer

The LLM will use retrieved memories as context to answer natural-language questions.

The system should ground answers in retrieved information and clearly handle cases where relevant information is not available.

---

## 13. Testing Architecture

Testing is required at multiple layers.

### Current Testing

- Spring application context tests.
- Memory service integration tests.
- Memory controller integration tests.
- CRUD behavior.
- Authentication requirements.
- User ownership checks.
- Cross-user access protection.

The latest reported test result was 19 tests passing with no failures or errors.

### Future Testing

- Registration and login integration tests.
- Invalid and expired JWT tests.
- Duplicate registration tests.
- Search correctness tests.
- Pagination and sorting tests.
- User isolation tests for search.
- AI retrieval evaluation.
- Embedding quality evaluation.
- LLM response grounding checks.
- Prompt regression tests.
- Latency and cost measurements.

---

## 14. Deployment Architecture — Future

The deployment design will be decided after the core features are complete.

Expected components:

- Java backend service.
- Python AI service.
- PostgreSQL database.
- Secret management.
- Logging and monitoring.
- HTTPS and reverse proxy.
- CI/CD pipeline.

The deployment architecture should be kept simple until actual scaling or availability requirements justify additional infrastructure.

---

## 15. Architectural Risks and Considerations

### Security

- Prevent cross-user memory access.
- Protect JWT signing secrets.
- Avoid logging passwords or access tokens.
- Validate all incoming requests.
- Apply authorization to every memory operation.

### Database

- Use database migrations.
- Add appropriate indexes.
- Plan backup and recovery.
- Handle transaction boundaries and concurrent writes.

### AI and Retrieval

- Prevent unsupported answers.
- Evaluate retrieval quality.
- Protect personal data sent to external AI providers.
- Handle unavailable AI services.
- Measure token usage, latency, and cost.

### Reliability

- Apply timeouts and controlled retries for external services.
- Use structured error responses.
- Add health checks and monitoring.
- Avoid unnecessary service dependencies.

---

## 16. Architecture Evolution Roadmap

| Phase | Focus | Status |
|---|---|---|
| Phase 1 | Project setup and Git | Complete |
| Phase 2 | Spring Boot application | Complete |
| Phase 3 | REST API foundation | Complete |
| Phase 4 | Persistence foundation | Complete |
| Phase 5 | JPA and database modeling | Complete |
| Phase 6 | Memory REST API | Complete |
| Phase 7 | Authentication and authorization | Implementation complete |
| Phase 8 | Memory search and retrieval | Next |
| Phase 9 | Python AI service foundation | Planned |
| Phase 10 | AI-assisted memory retrieval | Planned |
| Phase 11 | Evaluation and production hardening | Planned |
| Phase 12 | Deployment and operational readiness | Planned |

---

## 17. Architecture Maintenance Rules

1. Update this document when architecture decisions change.
2. Clearly distinguish implemented components from planned components.
3. Avoid documenting conceptual components as implemented features.
4. Keep security and data ownership requirements explicit.
5. Prefer simple architecture until requirements justify complexity.
6. Review architecture before introducing new infrastructure or dependencies.
7. Keep architecture aligned with the actual repository implementation.