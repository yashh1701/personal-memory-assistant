# Technical Design — Personal Memory Assistant AI

## 1. Purpose

This document describes the technical design and implementation of the Personal Memory Assistant AI application.

It covers the current Java backend implementation, including:

- Memory management.
- User registration and authentication.
- JWT-based authentication.
- Stateless session management.
- User-specific memory ownership.
- Database relationships.
- API contracts.
- Validation and exception handling.
- Testing strategy.

It also records the current technical direction for memory search, semantic retrieval, and future AI integration.

**Current implementation phase:** Phase 7 — Authentication and Authorization

**Backend technology:** Java 21, Spring Boot 4.1.3, Spring Security, Spring Data JPA, PostgreSQL.

---

## 2. Technology Stack

| Component | Technology |
|---|---|
| Programming language | Java 21 |
| Backend framework | Spring Boot 4.1.3 |
| Build tool | Maven |
| API development | Spring MVC |
| Security | Spring Security |
| Authentication | JWT |
| Password hashing | BCrypt |
| Persistence | Spring Data JPA |
| ORM | Hibernate |
| Database | PostgreSQL |
| Request validation | Jakarta Bean Validation |
| Testing | JUnit 5, Spring Boot Test, MockMvc |
| JWT library | JJWT 0.12.6 |
| Dependency injection | Spring IoC Container |
| Boilerplate reduction | Lombok |

Python, FastAPI, embeddings, vector search, and LLM integration are planned for future phases and are not part of the current implementation.

---

## 3. Application Architecture

The application follows a layered architecture.

### 3.1 Current Architecture

```text
                    Client / API Consumer
                            |
                            | HTTP Request
                            v
                 Spring Security Filter Chain
                            |
                            v
                  JWT Authentication Filter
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

### 3.2 Layer Responsibilities

#### Controller Layer

Package: `com.memoryassistant.controller`

Responsibilities:

- Receive HTTP requests.
- Map endpoints to application operations.
- Validate request DTOs.
- Delegate business operations to services.
- Return appropriate HTTP responses.

Current controllers:

- `MemoryController`
- `AuthController`

Controllers should not directly contain database queries or complex business logic.

#### Service Layer

Package: `com.memoryassistant.service`

Responsibilities:

- Implement application-level business logic.
- Coordinate repository operations.
- Handle memory ownership.
- Perform user registration.
- Generate and validate JWTs.
- Integrate with Spring Security authentication.

Current services include:

- `MemoryService`
- `RegistrationService`
- `JwtService`
- `UserDetailsServiceImpl`
- `CurrentUserService`

#### Repository Layer

Package: `com.memoryassistant.repository`

Responsibilities:

- Communicate with PostgreSQL through Spring Data JPA.
- Perform database operations.
- Retrieve records using defined repository methods.
- Support user-specific memory queries.

Current repositories:

- `MemoryRepository`
- `UserRepository`

#### Entity Layer

Package: `com.memoryassistant.entity`

Responsibilities:

- Represent database tables.
- Define entity relationships.
- Define persistence constraints.
- Maintain the domain data model.

Current entities:

- `User`
- `Memory`

#### Security Configuration Layer

Package: `com.memoryassistant.config`

Responsibilities:

- Configure Spring Security.
- Define public and protected endpoints.
- Configure password encoding.
- Configure stateless session management.
- Register the JWT authentication filter.

Current security components:

- `SecurityConfig`
- `JwtAuthenticationFilter`

#### Exception Layer

Package: `com.memoryassistant.exception`

Responsibilities:

- Handle application exceptions.
- Convert exceptions into consistent API error responses.
- Avoid exposing internal implementation details.

Current components:

- `GlobalExceptionHandler`
- `MemoryNotFoundException`

---

## 4. Database Design

PostgreSQL is the primary relational database and source of truth for application data.

The current database contains two main entities:

1. User
2. Memory

### 4.1 User Entity

The `User` entity represents a registered application user.

Current fields:

| Field | Purpose | Constraint |
|---|---|---|
| id | Unique user identifier | Primary key, generated |
| username | Login username | Not null, unique |
| email | User email address | Not null, unique |
| password | Encoded password | Not null |

The password field stores a BCrypt hash rather than the original password.

### 4.2 Memory Entity

The `Memory` entity represents information stored by a user.

Current fields:

| Field | Purpose |
|---|---|
| id | Unique memory identifier |
| title | Memory title |
| content | Memory content |
| createdAt | Memory creation timestamp |
| updatedAt | Last update timestamp |
| user | Owner of the memory |

The memory content is stored using PostgreSQL text storage.

The entity uses JPA lifecycle callbacks:

- `@PrePersist` initializes creation and update timestamps.
- `@PreUpdate` updates the modification timestamp.

### 4.3 User-Memory Relationship

The relationship is:

**One User → Many Memories**

**One Memory → One User**

The current `Memory` entity uses:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private User user;
```

This establishes a mandatory many-to-one relationship.

The `user_id` column in the memories table references the primary key of the users table.

Conceptual database relationship:

```text
+----------------------+
|        users         |
+----------------------+
| id (PK)              |
| username             |
| email                |
| password             |
+----------------------+
           |
           | 1
           |
           | N
+----------------------+
|       memories       |
+----------------------+
| id (PK)              |
| title                |
| content              |
| created_at           |
| updated_at           |
| user_id (FK)         |
+----------------------+
```

A memory cannot exist without an associated user.

The application obtains the owner from the authenticated identity. The client does not provide a `user_id` when creating a memory.

---

## 5. Authentication and Authorization Design

The application uses Spring Security with JWT-based authentication.

### 5.1 Authentication Approach

The selected approach is:

- Username and password for login.
- BCrypt for password hashing.
- JWT for authenticated API requests.
- Bearer token in the HTTP Authorization header.
- Stateless session management.

The backend does not rely on an HTTP session to maintain authentication between requests.

### 5.2 Registration Flow

Endpoint:

`POST /api/auth/register`

Request:

```json
{
  "username": "yash",
  "email": "yash@example.com",
  "password": "Password@123"
}
```

Flow:

```text
Client
  |
  | Registration Request
  v
AuthController
  |
  | Validate Request
  v
RegistrationService
  |
  | Check Username and Email
  v
UserRepository
  |
  | Encode Password using BCrypt
  v
PasswordEncoder
  |
  | Create User Entity
  v
UserRepository
  |
  | Save User
  v
PostgreSQL
```

Implementation responsibilities:

1. `AuthController` receives the registration request.
2. `@Valid` triggers DTO validation.
3. `RegistrationService` checks whether the username already exists.
4. It checks whether the email already exists.
5. `PasswordEncoder` encodes the password using BCrypt.
6. A new `User` entity is created.
7. `UserRepository` saves the user.

Successful response:

HTTP `201 Created`

Current response body:

```text
User registered successfully
```

Registration currently does not generate a JWT. The user must log in separately.

### 5.3 Registration DTO Validation

`RegisterRequestDto` defines the registration input contract.

Current validations:

- Username must not be blank.
- Email must not be blank.
- Email must have a valid email format.
- Password must not be blank.
- Password must contain at least eight characters.

The controller uses `@Valid` to trigger these validations.

### 5.4 Password Hashing

The application uses:

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

BCrypt is a password-hashing algorithm.

The original password is never stored directly in the database.

During registration:

```text
Plain Password
      |
      v
BCrypt PasswordEncoder
      |
      v
Hashed Password
      |
      v
PostgreSQL
```

During login, Spring Security verifies the submitted password against the stored BCrypt hash.

The application does not need to decrypt the stored password because password hashing is a one-way process.

### 5.5 Login Flow

Endpoint:

`POST /api/auth/login`

Request:

```json
{
  "username": "yash",
  "password": "Password@123"
}
```

Flow:

```text
Client
  |
  | Login Request
  v
AuthController
  |
  | Create Authentication Token
  v
AuthenticationManager
  |
  v
AuthenticationProvider
  |
  v
UserDetailsServiceImpl
  |
  | Find User by Username
  v
UserRepository
  |
  v
PostgreSQL
  |
  | Load UserDetails
  v
Password Verification
  |
  | Successful Authentication
  v
JwtService
  |
  | Generate JWT
  v
AuthController
  |
  v
Client Receives JWT
```

Implementation responsibilities:

1. `AuthController` receives username and password.
2. It creates a `UsernamePasswordAuthenticationToken`.
3. `AuthenticationManager` delegates authentication to the configured authentication provider.
4. `UserDetailsServiceImpl` retrieves the user from PostgreSQL.
5. Spring Security verifies the submitted password using the configured `PasswordEncoder`.
6. If authentication succeeds, `JwtService` generates a JWT.
7. The controller returns the token to the client.

The current response contains:

```json
{
  "token": "generated-jwt-token",
  "tokenType": "Bearer"
}
```

The exact JSON property names are defined by `AuthResponseDto`.

Invalid credentials result in an authentication failure handled by Spring Security.

---

## 6. JWT Design

### 6.1 Purpose of JWT

JWT stands for JSON Web Token.

It allows the server to identify an authenticated user through a signed token supplied with subsequent API requests.

The application uses the JJWT library for token creation and validation.

### 6.2 JWT Structure

A JWT contains three parts:

```text
Header.Payload.Signature
```

**Header**

Contains token metadata, including the signing algorithm.

**Payload**

Contains claims such as:

- Subject (username).
- Issued-at timestamp.
- Expiration timestamp.

**Signature**

Protects the token against unauthorized modification.

The current implementation uses a symmetric HMAC signing key.

Important: JWT payload data is encoded, not encrypted. Sensitive information such as passwords must never be included in the token.

### 6.3 Token Expiration

The current configuration uses:

```properties
jwt.expiration=900000
```

The value is in milliseconds.

900,000 milliseconds equals 15 minutes.

The token includes:

- Subject.
- Issued-at timestamp.
- Expiration timestamp.

### 6.4 JWT Generation

`JwtService` is responsible for generating tokens.

The token is signed using the configured secret key.

The signing secret is read from an environment variable through application configuration:

```properties
jwt.secret=${JWT_SECRET}
```

The actual secret must never be committed to Git.

### 6.5 JWT Validation

The application validates:

- Token signature.
- Token expiration.
- Username contained in the token.

The token is parsed using the configured signing key.

If the signature is invalid or the token has expired, it must not establish an authenticated identity.

### 6.6 Client Token Handling

After successful login, the client receives the JWT.

For subsequent protected requests, the client sends:

```http
Authorization: Bearer <JWT>
```

The backend verifies the token on each request.

The current implementation does not persist access tokens in the database.

Token storage on the client side is the responsibility of the client application and must be designed according to its security requirements.

---

## 7. JWT Authentication Filter

Class:

`JwtAuthenticationFilter`

Package:

`com.memoryassistant.config`

The filter extends:

```java
OncePerRequestFilter
```

Its purpose is to process JWT authentication for incoming requests.

### 7.1 Filter Responsibilities

1. Read the Authorization header.
2. Check whether the header starts with `Bearer `.
3. Extract the JWT.
4. Validate and extract the username.
5. Load the user through `UserDetailsServiceImpl`.
6. Verify the token against the loaded user.
7. Create an Authentication object.
8. Store the Authentication object in `SecurityContextHolder`.
9. Continue the filter chain.

### 7.2 Request Flow

```text
Incoming HTTP Request
        |
        v
Read Authorization Header
        |
        v
Bearer Token Present?
        |
       / \
      /   \
    No     Yes
    |       |
    |       v
    |   Extract JWT
    |       |
    |       v
    |   Validate JWT
    |       |
    |       v
    |   Extract Username
    |       |
    |       v
    |   Load UserDetails
    |       |
    |       v
    |   Validate Token
    |       |
    |       v
    |   Set Authentication
    |       |
    +-------+
        |
        v
Continue Filter Chain
```

When no bearer token is supplied, the filter continues without establishing authentication.

Protected endpoints are subsequently rejected by Spring Security if no authenticated identity is available.

An invalid token also does not establish authentication in the current filter implementation.

---

## 8. Stateless Session Management

The application configures:

```java
.sessionManagement(session ->
    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
)
```

### 8.1 What Stateless Means

In a traditional session-based application:

1. A user logs in.
2. The server creates an HTTP session.
3. The client receives a session identifier.
4. The server maintains session state.
5. The client sends the session identifier with subsequent requests.

In the current JWT-based approach:

1. A user logs in.
2. The server generates a JWT.
3. The client receives the token.
4. The client sends the token with each protected request.
5. The backend validates the token for that request.

The application does not use an HTTP session to persist authentication between requests.

### 8.2 Benefits

- No server-side HTTP session is required for authentication.
- Requests can be authenticated independently.
- The application is easier to scale horizontally without shared session storage.
- The API works naturally with mobile and separate frontend clients.

### 8.3 Trade-offs

- The client must supply a valid token with each protected request.
- Token expiration requires the client to authenticate again unless a refresh-token mechanism is introduced.
- Immediate token revocation is not provided by the current implementation.
- Signing-key security is critical.

Refresh tokens, token revocation, and key rotation are future security improvements, not current implemented features.

### 8.4 CSRF Configuration

The current security configuration disables CSRF protection.

This is based on the current API design, where authentication is supplied explicitly through the bearer token in the Authorization header rather than automatically through a browser session cookie.

This decision must be revisited if authentication changes to cookie-based storage.

Disabling CSRF is not automatically safe for every REST API.

---

## 9. Spring Security Configuration

Class:

`SecurityConfig`

Responsibilities:

- Configure password encoding.
- Expose AuthenticationManager.
- Configure the security filter chain.
- Permit authentication endpoints.
- Require authentication for other endpoints.
- Register the JWT filter.
- Configure stateless session management.

Current endpoint access policy:

| Endpoint | Access |
|---|---|
| `/api/auth/register` | Public |
| `/api/auth/login` | Public |
| `/api/memories/**` | Authentication required |
| Other endpoints | Authentication required by the current rule |

The JWT filter is added before:

`UsernamePasswordAuthenticationFilter`

This allows JWT authentication to be processed in the Spring Security filter chain.

---

## 10. Current User Identification

Class:

`CurrentUserService`

The service retrieves the authenticated identity from:

```java
SecurityContextHolder.getContext().getAuthentication()
```

It then uses the authenticated username to retrieve the corresponding `User` entity from `UserRepository`.

The application does not trust a user ID supplied by the client to determine memory ownership.

The authenticated identity is the source of truth.

This prevents a client from selecting another user's identity simply by modifying a request parameter or JSON field.

---

## 11. Memory Ownership and Authorization

Every memory belongs to one user.

The application enforces ownership during memory operations.

Current repository methods include:

```java
Optional<Memory> findByIdAndUser(Long id, User user);

List<Memory> findAllByUser(User user);
```

### 11.1 Create Memory

Flow:

```text
Authenticated Request
        |
        v
MemoryController
        |
        v
MemoryService
        |
        v
CurrentUserService
        |
        v
Retrieve Authenticated User
        |
        v
Set Memory Owner
        |
        v
MemoryRepository
        |
        v
PostgreSQL
```

The authenticated user is assigned to the memory before saving it.

### 11.2 Retrieve Memory by ID

The application retrieves a memory using both:

- Memory ID.
- Authenticated user.

The application does not retrieve a private memory based only on its ID.

### 11.3 Retrieve All Memories

The repository retrieves memories belonging only to the authenticated user.

### 11.4 Update Memory

The service verifies that the memory belongs to the authenticated user before updating it.

### 11.5 Delete Memory

The service verifies ownership before deleting the memory.

### 11.6 Security Benefit

This design protects against Broken Object Level Authorization (BOLA), also commonly associated with IDOR vulnerabilities.

Knowing another user's memory ID is not sufficient to access or modify that memory.

---

## 12. REST API Design

### 12.1 Authentication APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/register` | Register a user |
| POST | `/api/auth/login` | Authenticate and receive JWT |

### 12.2 Memory APIs

| Method | Endpoint | Purpose | Success status |
|---|---|---|---|
| POST | `/api/memories` | Create a memory | 201 Created |
| GET | `/api/memories/{id}` | Retrieve memory by ID | 200 OK |
| GET | `/api/memories` | Retrieve authenticated user's memories | 200 OK |
| PUT | `/api/memories/{id}` | Update a memory | 200 OK |
| DELETE | `/api/memories/{id}` | Delete a memory | 204 No Content |

All memory endpoints require authentication.

The authenticated user's identity determines which memory records can be accessed.

### 12.3 Request and Response DTOs

DTOs define the external API contract.

They keep request and response models separate from JPA entities.

The current project uses dedicated memory request and response DTOs, authentication DTOs, and validation annotations where appropriate.

---

## 13. Validation and Exception Handling

### 13.1 Request Validation

The application uses Jakarta Bean Validation.

Common annotations include:

- `@NotBlank`
- `@Email`
- `@Size`
- `@Valid`

Validation occurs at the API boundary.

Invalid request data is rejected before the relevant business operation proceeds.

### 13.2 Memory Not Found

`MemoryNotFoundException` represents a memory that cannot be found for the requested user and identifier.

The global exception handler converts this exception into HTTP 404 Not Found.

This also avoids revealing another user's private memory through an existence check.

### 13.3 Current Exception Handling Limitation

The current `GlobalExceptionHandler` handles validation errors and `MemoryNotFoundException`.

Registration currently uses `IllegalArgumentException` for duplicate usernames and email addresses.

A dedicated exception and an appropriate HTTP 409 Conflict response should be introduced as a follow-up improvement.

Invalid JWT and unauthenticated request handling should also be reviewed to ensure consistent HTTP 401 and 403 responses.

---

## 14. Testing Strategy and Current Verification

The application uses:

- JUnit 5.
- Spring Boot Test.
- MockMvc.
- PostgreSQL integration testing.

### 14.1 Memory Service Integration Tests

`MemoryServiceIntegrationTest` verifies:

- Memory creation and retrieval.
- Rejection of a blank title.
- Rejection of blank content.

### 14.2 Memory Controller Integration Tests

`MemoryControllerIntegrationTest` verifies:

- Memory creation.
- Invalid memory requests.
- Memory retrieval.
- Missing memory handling.
- Retrieving all current-user memories.
- Memory updates.
- Invalid update requests.
- Memory deletion.
- Missing memory update and deletion.
- Cross-user read protection.
- Cross-user update protection.
- Cross-user delete protection.
- User-specific memory listing.
- Blocking unauthenticated requests.

### 14.3 Latest Reported Test Result

The latest reported local Maven test execution:

```text
Tests run: 19
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

This confirms the existing automated test suite passed after the email field and stateless session configuration changes.

Dedicated automated registration and login tests are still a recommended follow-up.

---

## 15. Configuration and Secrets

The application uses externalized configuration.

Current database and JWT configuration:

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

Important rules:

- Database passwords must not be committed.
- JWT signing secrets must not be committed.
- Environment variables must be configured outside source control.
- Production secrets should be managed through an appropriate secret-management solution.

The current Hibernate schema configuration is suitable for development.

A versioned database migration approach such as Flyway or Liquibase should be introduced before production deployment.

---

## 16. Known Limitations and Future Improvements

The current implementation establishes the initial authenticated memory-management foundation.

The following improvements remain future work:

### Security Improvements

- Dedicated registration and login integration tests.
- Consistent authentication error responses.
- Dedicated duplicate-user exception handling.
- Email and username normalization.
- Refresh-token strategy, if required.
- Token revocation strategy, if required.
- Signing-key rotation.
- More detailed authorization policies if additional roles are introduced.

### Database Improvements

- Versioned database migrations.
- Database indexing based on actual query requirements.
- Backup and recovery strategy.
- Production database configuration.

### API Improvements

- Search endpoints.
- Pagination and sorting.
- More consistent error response contracts.
- API documentation.

These improvements should be introduced when their requirements are addressed, rather than adding unnecessary complexity now.

---

## 17. Future Memory Search and AI Retrieval Direction

Memory search is the next development phase.

The initial search implementation should first evaluate PostgreSQL capabilities.

Potential approaches:

1. Structured database queries.
2. Case-insensitive keyword matching.
3. PostgreSQL full-text search.
4. Semantic search using embeddings, if justified by requirements.

The initial search strategy should be selected based on:

- Search use cases.
- Data size.
- Search relevance.
- Query performance.
- Implementation complexity.

### Future AI Architecture

The planned AI-enabled architecture is:

```text
Client
  |
  v
Java Spring Boot Backend
  |
  | Authenticated Request
  v
Memory Retrieval
  |
  v
Python / FastAPI AI Service
  |
  +---- Embedding Generation
  |
  +---- Relevant Memory Retrieval
  |
  +---- Prompt Construction
  |
  +---- LLM Integration
  |
  v
Grounded AI Response
  |
  v
Java Backend
  |
  v
Client
```

The Java backend remains responsible for authentication, authorization, and core memory ownership.

The Python service will handle AI-related operations after its responsibilities and service contract are designed.

The system must ensure that retrieved memory context belongs to the authenticated user.

AI-generated responses must be grounded in retrieved memory data. Unsupported model-generated statements must not be represented as verified personal memories.

---

## 18. Design Principles

The following principles guide future implementation:

1. Keep controllers focused on HTTP handling.
2. Keep business logic in service classes.
3. Keep database operations in repositories.
4. Keep persistence entities separate from API DTOs.
5. Derive memory ownership from authenticated identity.
6. Never trust client-provided ownership identifiers.
7. Keep secrets outside source control.
8. Validate untrusted input.
9. Use database constraints to protect data integrity.
10. Test important behavior before marking tasks complete.
11. Prefer the simplest solution that satisfies the requirement.
12. Introduce AI and distributed components only when justified.

---

## 19. Document Maintenance

Update this document whenever an important implementation or design decision changes.

Keep the distinction clear between:

- Implemented and verified functionality.
- Implemented but not yet fully verified functionality.
- Planned functionality.
- Known limitations.

The actual repository source code and verified test results remain the source of truth for implementation status.