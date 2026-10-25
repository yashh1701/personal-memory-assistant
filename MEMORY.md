# Project Memory — Personal Memory Assistant AI

## 1. Project Identity

**Project:** Personal Memory Assistant AI

**Repository:** https://github.com/yashh1701/personal-memory-assistant

**Default branch:** `main`

**Current development phase:** Phase 5 — JPA and Database Modeling

**Current status:** Core persistence implementation and initial documentation are complete. Final Phase 5 review and documentation status synchronization remain in progress.

## 2. Product Goal

Build an AI-powered personal memory system that allows users to store information and retrieve it through natural-language interaction.

The initial focus is a reliable Java backend and PostgreSQL persistence layer. AI-assisted retrieval, embeddings, vector search, and Python services will be introduced incrementally after the core foundation is established.

## 3. Technology Stack

| Component | Current or planned technology |
|---|---|
| Java backend | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Build tool | Maven |
| Web layer | Spring MVC |
| Persistence | Spring Data JPA and Hibernate |
| Relational database | PostgreSQL |
| AI service | Python and FastAPI — planned |
| AI orchestration | LangChain — subject to requirements |
| Semantic retrieval | Embeddings and vector search — planned |

Only the Java backend and PostgreSQL foundation are currently implemented. Planned AI components are not considered implemented.

## 4. Repository Structure

The relevant Java backend structure is:

```text
backend/java-service/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── src/
    ├── main/
    │   ├── java/com/memoryassistant/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   │   └── Memory.java
    │   │   ├── exception/
    │   │   ├── repository/
    │   │   │   └── MemoryRepository.java
    │   │   ├── service/
    │   │   │   └── MemoryService.java
    │   │   └── MemoryAssistantApplication.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/memoryassistant/
            ├── MemoryAssistantApplicationTests.java
            └── MemoryServiceIntegrationTest.java
```

The repository root contains these six project documents:

- `PRD.md`
- `ARCHITECTURE.md`
- `DESIGN.md`
- `MEMORY.md`
- `RULES.md`
- `TASKS.md`

The repository structure above describes the relevant files known from the latest source review. It is not intended to list every file in the repository.

## 5. Completed Work

### Phase 1 — Project Setup and Git Foundation

- Established the project repository.
- Established the initial Git workflow.

### Phase 2 — First Running Spring Boot Application

- Created the Java Spring Boot application.
- Verified local application startup.

### Phase 3 — Backend Web/API Foundation

- Established the initial REST API foundation.
- Introduced request/response DTOs.
- Added request validation and centralized exception handling.
- Introduced service-layer separation.

### Phase 4 — Persistence and Database Foundation

- Configured PostgreSQL connectivity.
- Configured Spring Data JPA and Hibernate.
- Verified application startup with the configured database.

### Phase 5 — JPA and Database Modeling

Implemented the initial memory persistence foundation:

- Created the `Memory` entity.
- Mapped the entity to the `memories` table.
- Defined the primary identifier and required fields.
- Added creation and update timestamp callbacks.
- Created `MemoryRepository`, extending `JpaRepository<Memory, Long>`.
- Implemented `MemoryService` for memory creation and input validation.
- Added entity getters.
- Configured `spring.jpa.open-in-view=false`.
- Added integration tests for persistence/retrieval and invalid input.

Phase 5 remains in progress until its final review and documentation synchronization are complete.

## 6. Current Memory Data Model

The `Memory` entity contains:

| Field | Purpose |
|---|---|
| `id` | Generated primary identifier |
| `title` | Required memory title, maximum length 150 |
| `content` | Required memory content stored as text |
| `createdAt` | Creation timestamp, not updatable through normal entity updates |
| `updatedAt` | Timestamp refreshed during entity updates |

The entity uses JPA lifecycle callbacks:

- `@PrePersist` initializes the creation and update timestamps.
- `@PreUpdate` refreshes the update timestamp.

The current entity uses `Instant` for timestamps.

## 7. Service and Persistence Behavior

`MemoryService.createMemory(title, content)` currently:

1. Rejects a blank title.
2. Rejects blank content.
3. Constructs a `Memory` entity.
4. Saves it through `MemoryRepository`.
5. Returns the saved entity.

The method uses `@Transactional`.

The current service is not yet a complete REST API. API-level memory creation, retrieval, update, and deletion endpoints remain planned work.

## 8. Tests and Verification

The latest user-provided Maven test output reported:

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The four tests were reported across:

- `MemoryAssistantApplicationTests`
- `MemoryServiceIntegrationTest`

The memory integration tests cover:

- Creating a memory and verifying that it can be retrieved.
- Rejecting a blank title.
- Rejecting blank content.

The persistence test flushes and clears the persistence context before checking retrieval, helping verify that the record can be loaded independently of the previously managed entity instance.

**Verification limitation:** These are the latest reported test results, not a claim that tests have been rerun after the documentation commit. Rerun the tests if code changes are made.

## 9. Database Configuration

The current development configuration includes:

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

Database credentials are configured using an environment variable:

```properties
spring.datasource.password=${POSTGRES_PASSWORD}
```

Important decisions:

- Keep database credentials out of source control.
- `spring.jpa.open-in-view=false` avoids keeping the persistence context open for the full web request.
- Hibernate schema updates are currently used in development.
- A versioned database migration strategy must be introduced before production deployment.
- Mockito/Byte Buddy dynamic-agent warnings were previously observed during testing, but they did not cause the reported test failures.

## 10. Git and Documentation Status

The entity getter change was previously committed and pushed.

**Commit:** `c8dad1d`

**Commit message:** `add memory entity getters`

The six root documentation files have subsequently been pushed to the `main` branch.

Verified documentation files:

- `PRD.md`
- `ARCHITECTURE.md`
- `DESIGN.md`
- `MEMORY.md`
- `RULES.md`
- `TASKS.md`

The remote files were inspected through GitHub. The documentation describes the current persistence foundation and identifies future AI functionality as planned rather than implemented.

**Important:** This does not establish that the local working tree is clean or that no changes exist after the latest push. Check `git status` locally when resuming development.

## 11. Outstanding Phase 5 Work

The remaining work is limited to final review and accurate documentation status.

- [ ] Update `MEMORY.md` and `TASKS.md` so their status reflects the latest documentation push.
- [ ] Push the corrected documentation.
- [ ] Verify the corrected files on GitHub.
- [ ] Review the final Phase 5 checklist.
- [ ] Confirm the local Git working tree state.
- [ ] Close Phase 5 only after the final review is complete.

The core persistence implementation and initial test run are complete according to the current evidence.

## 12. Future Work

The following capabilities remain planned:

1. Complete memory REST API.
2. API request and response DTOs for memory operations.
3. Authentication and authorization.
4. User-specific memory ownership.
5. Memory update and deletion operations.
6. Search and retrieval improvements.
7. Python/FastAPI AI service foundation.
8. Embedding generation and semantic retrieval.
9. AI responses grounded in retrieved memory data.
10. AI evaluation, security hardening, observability, and deployment.

Production database migrations, security, privacy controls, and operational readiness must be addressed before production release.

## 13. Current Phase and Next Actions

**Current phase:** Phase 5 — JPA and Database Modeling.

**Immediate next actions:**

1. Save this updated `MEMORY