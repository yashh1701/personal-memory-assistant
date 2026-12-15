# Product Requirements Document (PRD)
# Personal Memory Assistant AI

## 1. Product Overview

### 1.1 Product Name

Personal Memory Assistant AI

### 1.2 Purpose

Personal Memory Assistant AI is an intelligent system designed to help users securely store, organize, search, and retrieve personal information using natural language.

The system aims to act as a personal knowledge and memory assistant, allowing users to save important information and retrieve it when needed without manually searching through multiple documents or notes.

### 1.3 Vision

Build a secure and scalable AI-powered personal memory system that can understand user queries, retrieve relevant stored information, and provide useful responses based on the user's personal data.

### 1.4 Current Development Approach

The product is being developed incrementally.

The first milestone is a reliable backend that supports:

- User registration and authentication.
- Secure memory management.
- Persistent memory storage.
- User-specific data access.

Search and AI-powered retrieval will be introduced in later development phases.

---

## 2. Problem Statement

People store important information across different places, including:

- Notes.
- Documents.
- Conversations.
- Personal records.
- Reminders.
- Work-related information.
- Learning materials.

Finding specific information later can be difficult and time-consuming.

Traditional note-taking applications generally require users to remember where information was saved and search for it manually.

This project aims to make personal information easier to store and retrieve through a centralized memory system with natural-language interaction.

---

## 3. Product Goals

The main goals are:

1. Provide secure user accounts.
2. Allow users to create and manage personal memories.
3. Ensure memories are private to their owners.
4. Support efficient memory search.
5. Enable natural-language memory retrieval.
6. Use AI to understand queries and identify relevant memories.
7. Generate responses grounded in stored personal information.
8. Build an architecture that can evolve without unnecessary complexity.

---

## 4. Target Users

The initial target users are individuals who want to maintain a personal knowledge and memory system.

Example use cases include:

- Remembering important personal details.
- Saving work-related information.
- Storing technical learning notes.
- Keeping track of decisions and plans.
- Retrieving information from previously stored memories.

The initial implementation focuses on individual user accounts.

---

## 5. Functional Requirements

### FR-01: User Registration

The system must allow a new user to create an account.

Registration information:

- Username.
- Email.
- Password.

Requirements:

- Username must not be blank.
- Email must be valid.
- Password must contain at least eight characters.
- Duplicate usernames must be rejected.
- Duplicate email addresses must be rejected.
- Passwords must be securely hashed before database storage.

**Current status:** Implemented.

API:

`POST /api/auth/register`

### FR-02: User Login

The system must allow registered users to authenticate using their username and password.

Requirements:

- Verify user credentials.
- Reject invalid credentials.
- Generate a JWT after successful authentication.
- Return the access token to the client.

**Current status:** Implemented.

API:

`POST /api/auth/login`

### FR-03: JWT Authentication

The system must authenticate protected API requests using JWT bearer tokens.

Requirements:

- Validate token signature.
- Validate token expiration.
- Extract the authenticated user's identity.
- Reject unauthorized access to protected resources.

Current access-token expiration: 15 minutes.

**Current status:** Implemented.

### FR-04: Create Memory

Authenticated users must be able to create memories.

Memory information:

- Title.
- Content.

Requirements:

- Title must be valid.
- Content must be valid.
- The memory must be associated with the authenticated user.
- Creation timestamp must be maintained.
- The memory must be stored in PostgreSQL.

**Current status:** Implemented.

API:

`POST /api/memories`

### FR-05: Retrieve Memory by ID

Authenticated users must be able to retrieve a memory using its ID.

Requirements:

- The requested memory must exist.
- The memory must belong to the authenticated user.
- Users must not access another user's memory.

**Current status:** Implemented.

API:

`GET /api/memories/{id}`

### FR-06: Retrieve All Memories

Authenticated users must be able to retrieve their stored memories.

Requirements:

- Return only memories belonging to the authenticated user.
- Do not expose memories belonging to other users.

**Current status:** Implemented.

API:

`GET /api/memories`

### FR-07: Update Memory

Authenticated users must be able to update their existing memories.

Requirements:

- Verify that the memory exists.
- Verify that the memory belongs to the authenticated user.
- Update the permitted fields.
- Maintain the updated timestamp.

**Current status:** Implemented.

API:

`PUT /api/memories/{id}`

### FR-08: Delete Memory

Authenticated users must be able to delete their own memories.

Requirements:

- Verify memory ownership.
- Delete the requested memory.
- Prevent deletion of another user's memory.

**Current status:** Implemented.

API:

`DELETE /api/memories/{id}`

### FR-09: Memory Search

Users must be able to search their own memories using keywords or phrases.

Potential capabilities:

- Exact matching.
- Case-insensitive matching.
- Partial matching.
- Full-text search.
- Pagination and sorting.

Search results must always be restricted to the authenticated user.

**Current status:** Planned — Phase 8.

### FR-10: Semantic Memory Retrieval

The system should retrieve memories based on meaning rather than relying only on exact keyword matches.

Example:

Stored memory:

"I started learning Spring Boot in January."

User query:

"When did I begin learning Spring Boot?"

The system should identify the relevant memory even if the wording differs.

**Current status:** Planned — future AI retrieval phases.

### FR-11: Natural-Language Questions

Users should be able to ask questions about their stored personal information.

Example:

- What technologies am I learning?
- What did I save about my current project?
- What decision did I make earlier?
- What information do I have about a particular topic?

The system should retrieve relevant memories and use them as context for generating an answer.

**Current status:** Planned.

### FR-12: Context-Grounded Responses

AI-generated answers should be based on retrieved user memories.

Requirements:

- Use relevant retrieved information.
- Avoid inventing personal facts.
- Handle missing information clearly.
- Distinguish stored information from unsupported assumptions.

**Current status:** Planned.

---

## 6. Non-Functional Requirements

### NFR-01: Security

- Passwords must never be stored in plain text.
- Authentication must be required for protected memory APIs.
- Users must only access their own memories.
- JWT secrets must be stored outside source control.
- Database credentials must be externalized.
- Incoming requests must be validated.
- Sensitive information must not be unnecessarily logged.

### NFR-02: Privacy

Personal information must be accessible only to the authorized user.

Future AI integrations must consider whether personal data is sent to external providers and how that data is handled.

### NFR-03: Maintainability

- Use a layered architecture.
- Separate API DTOs from persistence entities.
- Keep business logic in service classes.
- Use centralized exception handling.
- Maintain clear technical documentation.

### NFR-04: Scalability

The system should support future growth in:

- Number of users.
- Number of stored memories.
- Search operations.
- AI retrieval requests.

Scalability improvements should be introduced when justified by actual requirements and measurements.

### NFR-05: Reliability

- Handle invalid requests consistently.
- Handle database errors safely.
- Validate authentication before protected operations.
- Add appropriate timeout and failure handling for future external services.

### NFR-06: Performance

- Avoid unnecessary database queries.
- Add indexes when justified by query patterns.
- Introduce pagination for larger result sets.
- Measure search and AI retrieval latency.

### NFR-07: Testability

The application must support:

- Unit tests.
- Integration tests.
- API tests.
- Authorization tests.
- Search correctness tests.
- AI retrieval evaluation.

### NFR-08: Observability

Future production deployment should include:

- Structured logging.
- Health checks.
- Error monitoring.
- Request latency measurement.
- AI token and cost tracking.

---

## 7. High-Level Product Architecture

### Current Implementation

```text
Client Application
       |
       v
Spring Boot REST API
       |
       v
Spring Security + JWT
       |
       v
Controller Layer
       |
       v
Service Layer
       |
       v
Repository Layer
       |
       v
PostgreSQL
```

### Planned AI-Enabled Architecture

```text
Client Application
       |
       v
Java Spring Boot Backend
       |
       |-- Authentication
       |-- Authorization
       |-- Memory Management
       |
       v
Python AI Service
       |
       |-- Query Processing
       |-- Embedding Generation
       |-- Semantic Retrieval
       |-- LLM Integration
       |
       v
Vector Search / PostgreSQL
       |
       v
Retrieved Memories
       |
       v
LLM Response Generation
       |
       v
Client Application
```

The AI-enabled architecture is a future design, not an implemented feature.

---

## 8. Data Requirements

### 8.1 User

The User entity contains:

| Field | Description |
|---|---|
| id | Unique user identifier |
| username | Unique username |
| email | Unique email address |
| password | BCrypt-encoded password |

### 8.2 Memory

The Memory entity contains:

| Field | Description |
|---|---|
| id | Unique memory identifier |
| title | Memory title |
| content | Memory content |
| createdAt | Creation timestamp |
| updatedAt | Last modification timestamp |
| user | Owner of the memory |

### 8.3 Relationship

- One user can own multiple memories.
- Each memory belongs to exactly one user.
- A memory cannot exist without an owner.

---

## 9. API Requirements

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |

### Memory Management

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/memories` | Authenticated |
| GET | `/api/memories/{id}` | Authenticated |
| GET | `/api/memories` | Authenticated |
| PUT | `/api/memories/{id}` | Authenticated |
| DELETE | `/api/memories/{id}` | Authenticated |

Future search endpoints will be defined during Phase 8 after the search requirements and query behavior are finalized.

---

## 10. Security and Authorization Requirements

The system must enforce the following rules:

1. A user must authenticate before accessing memory APIs.
2. Passwords must be hashed using BCrypt.
3. JWT tokens must be validated on protected requests.
4. The authenticated user's identity must come from the security context.
5. The client must not control memory ownership by submitting a user ID.
6. Memory queries must include the authenticated owner.
7. Users must not retrieve, modify, or delete another user's memories.

These rules apply to future search and AI retrieval operations as well.

---

## 11. Future AI Requirements

The AI functionality will be developed after the core backend and search foundation.

Planned capabilities:

### 11.1 Embedding Generation

Convert stored memory content and user queries into vector representations.

### 11.2 Semantic Search

Retrieve memories based on semantic similarity.

### 11.3 Retrieval-Augmented Generation

Use retrieved memories as context for LLM response generation.

### 11.4 Grounded Responses

Responses should be based on relevant stored information.

### 11.5 Evaluation

Evaluate:

- Retrieval relevance.
- Retrieval precision and recall.
- Answer correctness.
- Unsupported claims.
- Latency.
- Token usage.
- Cost.

---

## 12. Out of Scope for the Initial Backend

The following capabilities are not part of the initial Java backend milestone:

- LLM-based response generation.
- Vector embeddings.
- Semantic search.
- Autonomous agents.
- Multi-agent orchestration.
- External AI provider integration.
- Complex distributed infrastructure.

These may be considered in later phases based on requirements.

---

## 13. Product Roadmap

| Phase | Scope | Status |
|---|---|---|
| Phase 1 | Project Setup and Git Foundation | Complete |
| Phase 2 | First Running Spring Boot Application | Complete |
| Phase 3 | Backend Web/API Foundation | Complete |
| Phase 4 | Persistence and Database Foundation | Complete |
| Phase 5 | JPA and Database Modeling | Complete |
| Phase 6 | Memory REST API | Complete |
| Phase 7 | Authentication and Authorization | Implementation complete |
| Phase 8 | Memory Search and Retrieval | Next |
| Phase 9 | Python AI Service Foundation | Planned |
| Phase 10 | AI-Assisted Memory Retrieval | Planned |
| Phase 11 | Evaluation and Production Hardening | Planned |
| Phase 12 | Deployment and Operational Readiness | Planned |

---

## 14. Acceptance Criteria

The initial backend milestone is considered complete when:

- A user can register.
- A user can log in.
- Passwords are stored as BCrypt hashes.
- Successful login returns a JWT.
- Protected memory APIs require authentication.
- An authenticated user can create memories.
- An authenticated user can retrieve their own memories.
- An authenticated user can update their own memories.
- An authenticated user can delete their own memories.
- A user cannot access another user's memories.
- Data is persisted in PostgreSQL.
- Relevant automated tests pass.

The next product milestone is memory search, with requirements and acceptance criteria to be finalized in Phase 8.

---

## 15. Product Development Rules

1. Implement requirements incrementally.
2. Do not introduce unnecessary complexity.
3. Prioritize security and data privacy.
4. Keep the implementation aligned with documented requirements.
5. Test important behavior before marking a feature complete.
6. Clearly distinguish implemented and planned capabilities.
7. Update this document when product scope or requirements change.
8. Do not begin AI integration before the foundational search and retrieval requirements are understood.