# Project Memory — Personal Memory Assistant AI

## 1. Project Identity

**Project:** Personal Memory Assistant AI

**Repository:** https://github.com/yashh1701/personal-memory-assistant

**Default branch:** `main`

**Current development phase:** Phase 5 — JPA and Database Modeling

**Current status:** In progress; final review and documentation setup are underway.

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
| Database | PostgreSQL |
| AI service | Python and FastAPI — planned |
| AI orchestration | LangChain — planned where useful |
| Semantic retrieval | Embeddings and vector search — planned |

Do not assume planned components are already implemented.

## 4. Repository Structure

Repository root:

```text
personal-memory-assistant/
├── .gitignore
├── ARCHITECTURE.md
├── DESIGN.md
├── MEMORY.md
├── PRD.md
├── RULES.md
├── TASKS.md
└── backend/
    └── java-service/
        ├── pom.xml
        ├── mvnw
        ├── mvnw.cmd
        └── src/
            ├── main/
            │   ├── java/com/memoryassistant/
            │   └── resources/application.properties
            └── test/
                └── java/com/memoryassistant/
```

The six root documentation files have been created locally and are being populated incrementally. Their current contents must be verified against Git before assuming they are committed.

## 5. Current Java Package Structure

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

The test package contains:

- `MemoryAssistantApplicationTests`
- `MemoryServiceIntegrationTest`

## 6. Completed Work

### Phase 1 — Project Setup and Git Foundation

Project repository and initial development foundation established.

### Phase 2 — First Running Spring Boot Application

The Java application starts successfully in the local development environment.

### Phase 3 — Backend Web/API Foundation

Established the initial REST API foundation, request/response DTOs, validation, centralized exception handling, and service-layer separation.

### Phase 4 — Persistence and Database Foundation

Configured PostgreSQL connectivity and JPA infrastructure. The application successfully connects to the local PostgreSQL database.

### Phase 5 — JPA and Database Modeling

Completed so far:

- Learned the relationship between JPA, Hibernate, entities, repositories, and database tables.
- Created the `Memory` entity mapped to the `memories` table.
- Added the `MemoryRepository` based on `JpaRepository<Memory, Long>`.
- Implemented memory creation and validation in `MemoryService`.
- Added validation tests for blank titles and blank content.
- Added a persistence integration test that flushes and clears the persistence context before verifying retrieval.
- Added getters for the ID, title, content, creation timestamp, and update timestamp.
- Configured `spring.jpa.open-in-view=false`.
- Removed temporary demonstration persistence code.
- Verified local compilation and tests.

## 7. Last Verified Test Results

The latest user-provided terminal output showed:

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The application also successfully connected to PostgreSQL in the observed local logs.

These are the latest reported results, not a claim that tests have been rerun after every subsequent documentation change.

## 8. Latest Git Status

The user committed and pushed the entity getter change.

**Commit:** `c8dad1d`

**Commit message:** `add memory entity getters`

The user subsequently ran `git status`, which reported:

```text
On branch main
Your branch is up to date with 'origin/main'.

nothing to commit, working tree clean
```

This clean status was verified before the six documentation files were created and populated. Recheck Git status before the next commit.

## 9. Current Entity Design

The `Memory` entity contains:

- `Long id`
- `String title`
- `String content`
- `Instant createdAt`
- `Instant updatedAt`

The entity uses JPA lifecycle callbacks to initialize timestamps before insertion and update `updatedAt` before a JPA-managed update.

The entity provides a protected no-argument constructor, a public title/content constructor, and public getters.

## 10. Current Validation and Persistence Behavior

`MemoryService` rejects blank titles and blank content using text validation.

The integration test checks that:

1. A valid memory can be created.
2. An identifier is assigned.
3. Pending persistence operations are flushed.
4. The persistence context is cleared.
5. The memory can subsequently be retrieved.
6. Blank title and blank content inputs are rejected.

## 11. Configuration and Production Considerations

- Database credentials should remain outside source control.
- The current development configuration uses Hibernate schema update behavior.
- A versioned database migration strategy must be introduced before production deployment.
- Mockito/Byte Buddy dynamic-agent warnings were observed during testing but did not cause the reported test failures.
- `spring.jpa.open-in-view=false` is configured for the REST backend.
- Authentication, authorization, user-specific memory ownership, and production deployment are future work.

## 12. Documentation Status

The following root files have been created locally:

- `PRD.md` — Product requirements and scope.
- `ARCHITECTURE.md` — High-level system components and data flows.
- `DESIGN.md` — Detailed technical design and implementation decisions.
- `MEMORY.md` — Current project state and continuity.
- `RULES.md` — Development and engineering rules.
- `TASKS.md` — Roadmap and task tracking.

The user has populated `PRD.md`, `ARCHITECTURE.md`, and `DESIGN.md` in the current conversation. `MEMORY.md` is being populated now. The contents of `RULES.md` and `TASKS.md` are still pending.

Confirm each document is saved and committed before treating the documentation setup as complete.

## 13. Current Phase and Next Actions

**Current phase:** Phase 5 — JPA and Database Modeling.

Phase 5 must not be marked complete until the final review and documentation setup are finished.

Next actions:

1. Save this content in `MEMORY.md`.
2. Populate `RULES.md`.
3. Populate `TASKS.md` with completed work and the remaining Phase 5 checklist.
4. Verify all six documentation files against the actual repository state.
5. Run `git status`, inspect the diff, and review the documentation changes.
6. Run the appropriate verification tests.
7. Commit and push the documentation.
8. Verify GitHub contains the final documentation.
9. Close Phase 5 only after the review is complete.
10. Begin Phase 6 only after the user agrees to proceed.

## 14. How to Resume in a New Chat

When continuing this project in a new conversation:

1. Read `RULES.md` for the engineering and mentoring workflow.
2. Read `PRD.md` for product requirements.
3. Read `ARCHITECTURE.md` and `DESIGN.md` for the current technical direction and implementation details.
4. Read `MEMORY.md` for the last known project state.
5. Read `TASKS.md` to identify completed work and the next action.
6. Inspect the latest GitHub source and local changes before making assumptions.
7. Continue from the first incomplete task without repeating completed phases.

Follow the workflow:

**Understand → Implement → Verify → Review → Document → Checkpoint → Stop.**

Do not jump ahead or mark work complete without verification.
