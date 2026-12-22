<!-- Sync Impact Report
- Version change: none → 1.0.0
- Modified principles: none (initial constitution)
- Added sections: all core principles, Technology & Standards, Development Workflow, Governance
- Removed sections: none
- Follow-up TODOs: none
-->

# Expense Tracker Constitution

## Core Principles

### I. Java-First Development
The project MUST use Java 25 with Spring Boot. REST endpoints, configuration, and
application code MUST follow established Java and Spring conventions. The rationale
is to keep the application predictable for beginners while using a modern, supported
platform.

### II. Modular Monolith Architecture
The application MUST begin and remain a modular monolith unless a documented need
for independent deployment or scaling requires otherwise. Microservices and distributed
coordination MUST NOT be introduced for convenience; the rationale is to minimize
operational complexity while preserving clear module boundaries.

### III. Clear Responsibility Boundaries
Controllers MUST handle HTTP concerns, services MUST implement application and business
rules, and repositories MUST handle persistence. Controllers MUST NOT contain business
logic, and services MUST NOT depend on transport-specific details. These boundaries
keep behavior readable, replaceable, and testable.

### IV. Financial Data Integrity
Monetary calculations MUST use appropriate decimal precision rather than floating-point
types. User input and persisted transactions MUST be validated for required fields,
valid amounts, and allowed state transitions. Invalid or ambiguous transactions MUST
be rejected and MUST NOT be silently corrected or partially persisted.

### V. Automated Testing
JUnit 5 and Mockito MUST be used for automated unit and integration testing. Business
rules MUST have meaningful coverage for success, failure, and boundary cases. Tests
MUST be deterministic and run before implementation is accepted.

### VI. Security by Design
Credentials, secrets, and environment-specific configuration MUST NOT be hardcoded.
Sensitive user data MUST be excluded from logs and unintended API responses. Security
controls MUST be applied at trust boundaries, and least-privilege access MUST be used.

### VII. Maintainability and Simplicity
Implementations MUST prefer simple, readable code over speculative abstractions.
New dependencies and architectural layers MUST be justified by a present requirement.
The rationale is to reduce cognitive and maintenance cost for a beginner-friendly
project.

### VIII. Human Review of AI-Generated Code
AI-generated code MUST be reviewed, tested, and verified before acceptance. The reviewer
MUST confirm correctness, security, maintainability, and alignment with this constitution;
automation MUST NOT replace human accountability.

## Technology & Standards

- The project MUST use Java 25 and Spring Boot for the application.
- REST APIs MUST be used for HTTP communication.
- Spring Data JPA MUST be used for data access.
- H2 MUST be used as the initial database and MAY be replaced only through an explicitly
  reviewed and documented migration.
- Third-party libraries SHOULD be minimized and MUST be compatible with the project goals.
- Source, configuration, and test data MUST avoid committed secrets.

## Development Workflow

1. Define the requirement and acceptance criteria before implementation.
2. Design the smallest maintainable change and document any architectural tradeoffs.
3. Add or update automated tests for affected behavior, including meaningful boundary cases.
4. Implement the change within the modular boundaries defined by this constitution.
5. Run available tests and relevant checks before review.
6. Review the change for correctness, security, data integrity, readability, and scope.
7. Merge only changes that satisfy the constitution and applicable acceptance criteria.

A change SHOULD be split into independently reviewable units. Unresolved defects or
security concerns MUST block acceptance until resolved or formally documented.

## Governance

This constitution supersedes conflicting local practices and project guidance. Amendments
require a documented proposal, review of impact, and an updated constitution version.
All pull requests and reviews MUST verify compliance with these principles.

Versioning follows Semantic Versioning: a MAJOR version is required for backward-incompatible
governance or principle redefinitions, a MINOR version is required for a new principle or
material guidance expansion, and a PATCH version is required for clarification or
non-semantic refinements.

Compliance reviews MUST check architectural boundaries, financial data handling, test
coverage, security practices, maintainability, and human verification of AI-assisted work.
Any exception MUST be documented with scope, rationale, and an expiration or removal plan.

**Version**: 1.0.0 | **Ratified**: 2026-12-09 | **Last Amended**: 2026-12-09
