# System Architecture — Personal Memory Assistant AI

## 1. Purpose

This document describes the high-level architecture of the Personal Memory Assistant AI project, including component responsibilities, communication boundaries, data flow, and planned evolution.

The architecture is designed to support incremental development: first establish reliable memory persistence, then add retrieval capabilities, and finally integrate AI-assisted retrieval.

**Status:** Initial architecture
**Version:** 1.0

## 2. Architecture Principles

The system follows these principles:

1. **Separation of concerns:** API handling, business logic, persistence, and AI responsibilities remain distinct.
2. **Simple first:** Start with the smallest architecture that satisfies current requirements.
3. **Explicit boundaries:** The Java backend owns core application rules and memory persistence.
4. **Data integrity:** PostgreSQL is the source of truth for stored memory records.
5. **Testability:** Components should be testable independently where practical.
6. **Privacy by design:** Memory content and credentials must be protected.
7. **Incremental evolution:** Introduce additional infrastructure only when a requirement justifies it.

## 3. High-Level Architecture

### 3.1 Current Foundation

```text
Client / API Consumer
        |
        | HTTP request
        v
Spring MVC Controller
        |
        v
Service Layer
        |
        v
Spring Data JPA Repository
        |
        v
PostgreSQL Database
```

The current Java service provides the initial backend foundation. The memory entity, repository, service logic, validation, and PostgreSQL integration form the core persistence path.

### 3.2 Planned AI-Enabled Architecture

```text
Client / API Consumer
        |
        v
Java Spring Boot Backend
        |
        +---- Application rules and access control
        |
        +---- Memory persistence ------> PostgreSQL
        |
        +---- AI service integration
                     |
                     v
              Python / FastAPI
                     |
                     +---- Retrieval and orchestration
                     |
                     +---- Embedding model
                     |
                     +---- LLM provider
```

This is a target direction, not a description of fully implemented functionality. The communication protocol, authentication between services, retrieval strategy, and model provider will be decided before AI integration.

## 4. Component Responsibilities

### 4.1 Java Backend

**Technology:** Java 21 and Spring Boot

Responsibilities:

- Expose REST endpoints.
- Validate API requests.
- Apply application and business rules.
- Coordinate persistence operations.
- Return consistent API responses and errors.
- Enforce authentication and authorization when introduced.
- Integrate with the AI service when that capability is implemented.

### 4.2 Controller Layer

The controller layer handles HTTP requests and responses.

Responsibilities:

- Map endpoints to application operations.
- Receive and validate request data.
- Delegate business operations to services.
- Return suitable HTTP status codes and response DTOs.

Controllers should not contain database queries or complex business rules.

### 4.3 Service Layer

The service layer contains application-level business logic.

Responsibilities:

- Validate memory-related business rules.
- Coordinate repository operations.
- Define transaction boundaries where needed.
- Handle application-level decisions independently of HTTP details.

### 4.4 Repository Layer

The repository layer provides data-access operations through Spring Data JPA.

Responsibilities:

- Save and retrieve memory entities.
- Provide standard database operations.
- Support future queries as search requirements are introduced.

Repository interfaces should not become a place for HTTP handling or AI orchestration.

### 4.5 Entity Layer

The entity layer represents persisted domain data.

The initial `Memory` entity includes:

- `id`
- `title`
- `content`
- `createdAt`
- `updatedAt`

JPA annotations define the mapping between the Java entity and the database table.

API request and response models should be designed separately from persistence entities when the API requires them.

### 4.6 PostgreSQL

PostgreSQL is the relational source of truth for core memory records.

Responsibilities:

- Persist memory data.
- Enforce database constraints.
- Provide transactional data operations.
- Support structured queries and future retrieval requirements.

Schema changes are currently managed through the development configuration. A versioned migration approach must be established before production deployment.

### 4.7 Future Python AI Service

**Planned technology:** Python and FastAPI

Potential responsibilities:

- Coordinate retrieval and language-model operations.
- Generate embeddings when required.
- Retrieve relevant memories.
- Construct prompts using retrieved context.
- Validate or structure model responses.
- Return AI-assisted results to the Java backend.

The Java/Python service boundary and ownership of AI-related data will be documented before this component is implemented.

### 4.8 Future AI and Retrieval Components

Potential components include:

- Embedding models.
- Vector similarity search using PostgreSQL with pgvector, subject to evaluation.
- A language model provider.
- Retrieval evaluation and answer-grounding checks.

These components are not required for the initial persistence foundation.

## 5. Main Data Flows

### 5.1 Store a Memory

1. A client submits a memory request.
2. The controller receives and validates the request.
3. The service applies business rules.
4. The repository persists the entity through JPA.
5. PostgreSQL stores the record.
6. The application returns the appropriate response.

### 5.2 Retrieve a Memory

1. A client requests a memory by identifier.
2. The controller delegates to the service.
3. The service requests the record through the repository.
4. PostgreSQL supplies the stored data through JPA.
5. The application returns the memory or a suitable not-found response.

The exact public endpoints and response DTOs will be documented when the memory API is implemented.

### 5.3 Future AI-Assisted Retrieval

1. A client submits a natural-language question.
2. The Java backend verifies access and coordinates the operation.
3. The AI service retrieves relevant memory context.
4. The language model generates a response grounded in that context.
5. The result is returned to the client.

The system must not treat unsupported model-generated statements as verified facts from stored memories.

## 6. Data Ownership and Boundaries

- **PostgreSQL:** Source of truth for persisted memory records.
- **Java backend:** Owns core application rules and memory persistence operations.
- **Python AI service:** Planned owner of AI orchestration and model-facing operations.
- **External model provider:** Supplies model inference when configured.

Embedding storage, model-provider selection, and ownership of derived data remain subject to future design decisions.

## 7. Security and Privacy Boundaries

Before production use, the system must address:

- Authentication and authorization.
- Ownership checks for each user's memories.
- Secure handling of database credentials and model API keys.
- Input validation and safe error responses.
- Protection against unauthorized data access.
- Safe logging and monitoring of sensitive information.
- Authentication and authorization between Java and Python services.
- Retention and deletion of memory data.

No memory should be exposed to a user solely because its identifier is known.

## 8. Failure Handling

The design must account for:

- Invalid client requests.
- Missing memory records.
- Database connection failures.
- Transaction failures.
- AI service timeouts or unavailability.
- Model-provider rate limits and errors.
- Invalid or ungrounded model responses.

Failures should be handled at the appropriate layer, with useful error responses and without exposing internal secrets or sensitive implementation details.

AI failures should not corrupt persisted memories.

## 9. Deployment Direction

The initial development environment uses a local Java backend and PostgreSQL database.

Future deployment decisions must address:

- Application configuration and secret management.
- Database migrations and backups.
- HTTPS and access control.
- Health checks and observability.
- Service timeouts and graceful failure handling.
- Resource usage, availability, and cost.

Containerization, cloud hosting, caching, queues, and additional infrastructure will be introduced only when deployment or workload requirements justify them.

## 10. Testing Strategy

The architecture supports multiple testing levels:

- **Unit tests:** Validate isolated business rules.
- **Integration tests:** Verify service, repository, JPA, and database behavior.
- **API tests:** Verify HTTP contracts, validation, and error responses.
- **AI evaluation tests:** Later measure retrieval relevance, groundedness, latency, and cost.
- **Failure tests:** Verify behavior during database, AI-service, and provider failures.

Tests must distinguish deterministic application behavior from probabilistic model output.

## 11. Architectural Evolution

The architecture will evolve in stages:

1. Establish the Java application and database foundation.
2. Complete memory persistence and REST APIs.
3. Introduce authentication and user-specific access control.
4. Add basic search and evaluate retrieval requirements.
5. Introduce AI-assisted retrieval and the Python service.
6. Evaluate embeddings, vector search, and model providers.
7. Add production hardening, observability, deployment, and performance improvements.

Each stage should be implemented and verified before adding unnecessary complexity.

## 12. Document Maintenance

Update this document when a major component, service boundary, data flow, technology decision, or deployment strategy changes.

Keep the current architecture distinct from planned architecture so the document remains an accurate representation of the project.
