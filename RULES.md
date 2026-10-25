# Project Engineering Rules — Personal Memory Assistant AI

## 1. Purpose

This document defines the engineering, coding, testing, security, documentation, and Git workflow rules for the Personal Memory Assistant AI project.

These rules apply throughout development unless an explicit, documented decision changes them.

## 2. Core Development Principles

1. Build incrementally. Do not implement multiple major features in one step.
2. Prefer the simplest solution that satisfies the current requirements.
3. Understand the requirement and design before writing code.
4. Keep application behavior consistent with the PRD and technical design.
5. Do not introduce dependencies, services, or abstractions without a clear reason.
6. Verify changes with appropriate tests before considering them complete.
7. Document important architectural and implementation decisions.
8. Distinguish implemented functionality from planned functionality.

## 3. Required Development Workflow

For each meaningful change, follow:

**Understand → Plan → Implement → Test → Review → Document → Commit**

Before implementation:

- Identify the requirement and its acceptance criteria.
- Inspect the relevant source files.
- Explain the intended change and its trade-offs.
- Identify potential risks and affected components.

After implementation:

- Review the code and diff.
- Run the appropriate tests.
- Investigate failures rather than ignoring them.
- Update documentation when necessary.
- Commit only reviewed changes.

Do not claim a change is verified unless the relevant verification was actually performed.

## 4. Incremental Learning and Mentoring

Development should support independent engineering skills.

For each important concept, explain:

- What it is.
- Why it is needed.
- How it works.
- Relevant internals.
- Alternatives and trade-offs.
- Common mistakes.
- Production considerations.
- How to verify it.

Prefer small implementations and focused exercises over large, unexplained code dumps.

After each meaningful step, provide a checkpoint and stop. Continue when the user asks to proceed or clearly authorizes the next step.

## 5. Java and Spring Boot Rules

- Use Java 21 for the Java backend.
- Follow the project's configured Spring Boot version.
- Keep controllers focused on HTTP handling.
- Put business logic in the service layer.
- Use repositories for data access.
- Use DTOs for external request and response contracts where appropriate.
- Keep persistence entities separate from public API contracts.
- Use constructor-based dependency injection for application components where appropriate.
- Use clear, descriptive class and method names.
- Avoid unnecessary inheritance, abstractions, and framework complexity.
- Define transaction boundaries deliberately.
- Use centralized exception handling for consistent API errors.

## 6. Validation and Error Handling

- Validate untrusted input at the application boundary.
- Enforce business rules in the service layer where appropriate.
- Use database constraints to protect data integrity.
- Return meaningful, consistent error responses.
- Use suitable HTTP status codes for API failures.
- Do not expose stack traces, credentials, SQL details, or internal secrets to clients.
- Avoid catching exceptions without handling them meaningfully.
- Preserve the original failure information in appropriate internal logs.

## 7. Database and Persistence Rules

- Use PostgreSQL as the relational source of truth for memory records.
- Use JPA and Spring Data repositories for normal persistence operations.
- Keep database credentials outside source control.
- Avoid destructive database operations without understanding their impact.
- Review entity-to-table mappings and database constraints.
- Test persistence behavior using the actual configured database when integration testing requires it.
- Understand the difference between flushing and committing a transaction.
- Use transactions for operations that require atomicity.
- Introduce versioned database migrations before production deployment.
- Do not rely on automatic Hibernate schema updates as the production migration strategy.

## 8. Testing Rules

- Write tests for important business behavior.
- Test valid inputs and invalid inputs.
- Test persistence behavior and relevant database constraints.
- Add API tests when endpoint contracts are introduced.
- Include edge cases and failure scenarios where appropriate.
- Keep tests deterministic and independent where practical.
- Do not weaken or remove tests merely to make a build pass.
- Investigate test failures before changing production code.
- Run the relevant verification commands after meaningful changes.
- Record actual test results accurately.

For AI features, additionally evaluate retrieval relevance, response groundedness, structured-output validity, prompt regressions, latency, and cost.

## 9. Security and Privacy Rules

- Never commit passwords, API keys, access tokens, private keys, or production credentials.
- Use environment variables or an appropriate secret-management system.
- Never assume that a private repository is a secure secret store.
- Validate and authorize access to protected resources.
- Introduce user-specific memory ownership before supporting multiple users' private data.
- Avoid logging complete memory contents unless there is a justified and controlled need.
- Do not expose sensitive information through error messages.
- Treat retrieved documents and model-generated text as untrusted input.
- Apply least-privilege permissions to external integrations and services.
- Review dependencies and their security implications before adding them.

## 10. AI and LLM Engineering Rules

- Introduce AI capabilities only when the underlying requirement is clear.
- Do not use an agent when a simple function or deterministic workflow is sufficient.
- Treat retrieved memories as evidence, not as permission to invent facts.
- Distinguish information supported by memory from model inference.
- Evaluate retrieval quality separately from final answer quality.
- Validate structured model output before using it.
- Design timeouts and failure handling for external model providers.
- Consider rate limits, latency, token usage, and cost.
- Never send private memory data to an external provider without an appropriate privacy and data-handling decision.
- Protect tool execution and retrieval pipelines against prompt injection and unauthorized data access.

## 11. Dependencies and Architecture

Before introducing a dependency or infrastructure component:

1. Identify the requirement it satisfies.
2. Consider whether the standard library or existing dependencies are sufficient.
3. Compare viable alternatives.
4. Evaluate maintenance, security, complexity, and cost.
5. Add it only when the benefits justify the trade-off.

Do not introduce microservices, queues, caches, vector databases, or distributed infrastructure merely because they are commonly used in production systems.

## 12. Configuration and Environments

- Keep environment-specific configuration outside application logic.
- Use environment variables for secrets and environment-specific credentials.
- Avoid committing machine-specific configuration unnecessarily.
- Document required configuration keys without publishing their secret values.
- Keep development and production database behavior distinct.
- Verify configuration changes by running the relevant application or tests.

## 13. Documentation Rules

Maintain these root documents:

- `PRD.md` — product requirements and scope.
- `ARCHITECTURE.md` — high-level components and system boundaries.
- `DESIGN.md` — detailed implementation decisions.
- `MEMORY.md` — current state and continuation notes.
- `RULES.md` — engineering standards and workflow.
- `TASKS.md` — roadmap and task tracking.

Update documentation when requirements, architecture, implementation decisions, or project status materially change.

Never mark planned functionality as implemented without verification.

## 14. Git Rules

Follow:

**Change → Test → Review Diff → Commit → Push → Verify**

- Use meaningful commit messages.
- Keep commits focused on related changes.
- Inspect `git status` and `git diff` before committing.
- Do not commit generated build output or local secrets.
- Do not overwrite or discard user changes without permission.
- Confirm the repository root before using repository-relative paths.
- Verify remote synchronization after pushing.
- Keep the working tree clean when a step is complete, unless intentionally leaving documented work in progress.

## 15. Production Readiness

Before production release, review:

- Authentication and authorization.
- Input validation and data protection.
- Database migrations, backup, and recovery.
- Logging, monitoring, and health checks.
- Error handling, timeouts, and retry behavior.
- Dependency vulnerabilities.
- Performance and resource usage.
- Privacy and data retention.
- Deployment and rollback procedures.
- Operational cost and availability requirements.

Passing local tests alone does not establish production readiness.

## 16. Change Management

For significant engineering decisions, record:

- Context and requirement.
- Considered alternatives.
- Selected approach.
- Reasons and trade-offs.
- Consequences and follow-up actions.

Prefer small, reviewable changes. Avoid unrelated refactoring during focused implementation steps.

## 17. Rule Changes

Update this document when the project workflow or engineering standards change.

When a rule conflicts with a concrete technical requirement, document the decision and rationale rather than silently ignoring the rule.
