# Technical Design — Personal Memory Assistant AI

## 1. Purpose

This document describes the detailed technical design of the Personal Memory Assistant AI, starting with the Java backend and memory persistence foundation.

It records implementation decisions, component responsibilities, data constraints, transaction behavior, and testing expectations.

**Status:** Initial design
**Version:** 1.0

## 2. Current Technology Stack

| Component | Technology |
|---|---|
| Programming language | Java 21 |
| Application framework | Spring Boot 4.1.1 |
| Build tool | Maven |
| Web framework | Spring MVC |
| Persistence abstraction | Spring Data JPA |
| ORM implementation | Hibernate |
| Database | PostgreSQL |
| Testing | JUnit 5 and Spring Boot Test |

Python, FastAPI, embeddings, vector search, and language-model integration are planned for later stages.

## 3. Package Organization

The Java service currently follows this package structure:

```text
com.memoryassistant
├── controller
│   └── HealthController
├── dto
│   ├── ApiErrorResponse
│   ├── HealthResponse
│   └── MessageRequest
├── entity
│   └── Memory
├── exception
│   └── GlobalExceptionHandler
├── repository
│   └── MemoryRepository
├── service
│   ├── EchoService
│   └── MemoryService
└── MemoryAssistantApplication
```

This structure separates HTTP handling, request/response models, persistence entities, exception handling, database access, and business logic.

New classes should be added to the appropriate package rather than placing all application logic in controllers.

## 4. Memory Domain Model

### 4.1 Memory Entity

The `Memory` class represents a persisted memory record.

| Field | Java type | Database purpose |
|---|---|---|
| `id` | `Long` | Primary identifier |
| `title` | `String` | Required title, maximum 150 characters |
| `content` | `String` | Required memory content stored as text |
| `createdAt` | `Instant` | Creation timestamp |
| `updatedAt` | `Instant` | Last-update timestamp |

The entity maps to the `memories` table.

### 4.2 Entity Constraints

The current entity uses JPA annotations to express these constraints:

- `@Entity` marks the class as a persistent entity.
- `@Table(name = "memories")` specifies the table name.
- `@Id` identifies the primary key.
- `@GeneratedValue` delegates identifier generation to the configured persistence provider and strategy.
- `@Column(nullable = false)` marks required columns.
- `@Column(length = 150)` limits the title column's declared length.
- `columnDefinition = "TEXT"` requests a text column for memory content.
- `updatable = false` prevents normal JPA updates from changing `createdAt`.

Database schema generation and migration behavior are controlled separately through application configuration.

### 4.3 Timestamp Lifecycle

The entity uses JPA lifecycle callbacks:

- `@PrePersist` initializes `createdAt` and `updatedAt` before the first persistence operation.
- `@PreUpdate` refreshes `updatedAt` before a JPA-managed update.

The application uses `Instant` to represent timestamps as points on the UTC timeline.

These callbacks apply to the relevant JPA lifecycle operations. They are not a substitute for database-level rules when data is modified outside the JPA lifecycle.

### 4.4 Constructors and Accessors

The entity provides:

- A protected no-argument constructor for JPA.
- A public constructor for creating a memory with a title and content.
- Public getters for reading the identifier, title, content, and timestamps.

Application code should modify persisted data through deliberate service operations rather than exposing unrestricted mutation.

## 5. Persistence Design

### 5.1 Repository

`MemoryRepository` extends:

```java
JpaRepository<Memory, Long>
```

Spring Data JPA supplies common operations such as:

- `save(...)`
- `findById(...)`
- `findAll()`
- `deleteById(...)`
- `existsById(...)`

These methods provide persistence operations without requiring a custom implementation for each basic operation.

### 5.2 Service Layer

`MemoryService` coordinates memory creation and persistence.

The current creation flow is:

1. Receive the title and content.
2. Reject a blank title.
3. Reject blank content.
4. Construct a `Memory`.
5. Save it through `MemoryRepository`.
6. Return the saved entity to the caller.

The service uses Spring's transaction management for the creation operation.

Business validation provides meaningful application errors, while database constraints provide an additional integrity boundary.

### 5.3 Transaction Behavior

A transaction groups database operations into a logical unit of work.

For the memory creation flow, transaction management ensures that persistence operations participate in the transaction boundary established by Spring.

The exact commit and rollback behavior depends on the transaction configuration and whether an exception is allowed to propagate through the transactional boundary.

The persistence context tracks managed entities. Hibernate can synchronize pending changes with the database during a flush, while commit completes the transaction.

A flush is not the same as a commit.

## 6. Validation Design

The service uses text validation to reject blank titles and content.

Examples:

| Input | Expected result |
|---|---|
| `"Java Notes"` | Valid title |
| `""` | Invalid title |
| `"   "` | Invalid title |
| `"Remember the meeting"` | Valid content |
| Blank or whitespace-only content | Invalid content |

Input validation should exist at the API boundary when endpoints accept client requests, with business rules enforced in the service where appropriate.

Database constraints remain necessary because application validation alone cannot protect against every possible data-writing path.

## 7. API Design Direction

The application has an initial REST API foundation. The complete public memory API will be designed as the relevant endpoints are implemented.

The intended API design principles are:

- Use request DTOs to validate incoming data.
- Use response DTOs to control the public response shape.
- Keep persistence entities separate from external API contracts.
- Use appropriate HTTP methods and status codes.
- Return consistent error responses.
- Distinguish invalid input, missing resources, and unexpected server errors.

The exact memory endpoint paths, DTO fields, and status codes must be documented when that API is finalized.

## 8. Error Handling

The application includes centralized exception-handling infrastructure.

Expected error categories include:

- Invalid request data.
- Business validation failures.
- Missing memory records.
- Database or transaction failures.
- Unexpected application errors.

Responses should provide useful information without revealing SQL details, stack traces, credentials, or other internal implementation details to clients.

Exception handling must preserve the correct HTTP status for each error category.

## 9. Testing Design

The current tests cover the Spring application context and memory-service behavior.

The memory integration tests verify:

- Creating a memory and receiving an assigned identifier.
- Flushing and clearing the persistence context before verifying retrieval.
- Rejecting a blank title.
- Rejecting blank content.

Calling `flush()` synchronizes pending persistence-context changes with the database. Calling `clear()` detaches managed entities, allowing a later repository lookup to verify retrieval independently of the previous managed entity instance.

These tests provide useful evidence of persistence behavior, but they do not replace broader API, security, concurrency, or production failure testing.

## 10. Configuration and Schema Management

Database connection settings are supplied through application configuration and environment variables.

Credentials must not be committed to source control.

The current development configuration uses Hibernate schema update behavior. Before production deployment, the project should adopt versioned database migrations and a controlled schema-change process.

Schema changes should be reviewed and tested before deployment to avoid unintended data loss or incompatible application/database versions.

## 11. Future Design Decisions

The following topics will be designed when the corresponding features are introduced:

- Memory update and deletion behavior.
- Request and response DTOs for memory operations.
- Authentication, authorization, and memory ownership.
- Pagination and search APIs.
- Database migration tooling.
- Python/FastAPI service contracts.
- Embedding generation and vector retrieval.
- AI response grounding and evaluation.
- Timeouts, retries, observability, and deployment.

## 12. Document Maintenance

Update this document when an implementation decision changes, a component is introduced, or a feature's technical behavior is finalized.

Clearly distinguish verified implementation details from planned design.
