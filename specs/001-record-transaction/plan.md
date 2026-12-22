# Implementation Plan: Record a Transaction

**Branch**: `001-record-transaction` | **Date**: 2026-12-09 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-record-transaction/spec.md`

## Summary

Implement a single REST operation that records an income or expense transaction. The service
will validate a positive decimal amount, predefined category, transaction type, date, and
optional description; persist the result through Spring Data JPA in H2; and return a stable
resource representation or field-specific validation errors. The implementation will remain
inside one Spring Boot modular-monolith package with controller, service, domain, and
repository boundaries.

## Technical Context

**Language/Version**: Java 25

**Primary Dependencies**: Spring Boot, Spring Web, Spring Validation, Spring Data JPA, H2

**Storage**: H2 in-memory database for initial development and testing

**Testing**: JUnit 5, Mockito, Spring Boot test support for integration tests

**Target Platform**: Server-side REST application

**Project Type**: Modular monolith web service

**Performance Goals**: Record a transaction promptly for the single-user development scope;
no specific load target is defined

**Constraints**: Positive amounts; at most 2 decimal places; no future dates; H2 initially;
no authentication or reporting infrastructure; descriptions limited to 500 characters after trimming;
category applicability constrained by transaction type

**Scale/Scope**: Small single-user application and one create-transaction operation

**Clarifications Pending**:

- Currency representation and default currency

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- Java 25 and Spring Boot: PASS.
- Modular monolith with clear module boundaries: PASS; no microservices or distributed components.
- Controller, service, and repository separation: PASS.
- Financial precision and validation: PASS when `BigDecimal` and `DECIMAL(19, 2)` are used.
- JUnit 5 and Mockito: PASS; unit and integration coverage are planned.
- Security and secret handling: PASS; no credentials or sensitive fields are introduced.
- Maintainability and simplicity: PASS; standard Spring components only.
- Human review: PASS as a process gate; no implementation occurs in this phase.

## Post-Design Constitution Re-check

- Java 25 and Spring Boot: PASS.
- Modular monolith: PASS; one transaction package with no distributed dependencies.
- Responsibility boundaries: PASS; the contracts separate HTTP from service and persistence.
- Financial integrity: PASS; `BigDecimal`, decimal database storage, positive amount, and date rules are defined.
- Testing: PASS; unit, controller, and H2 integration test coverage are specified.
- Security: PASS; no credentials or sensitive fields are introduced.
- Maintainability: PASS; only standard Spring components and one REST operation are proposed.
- Scope: PASS; no editing, deletion, listing, budgeting, recurrence, authentication, or reporting is included.

## Remaining Decisions

The following item does not block the technical plan but should be confirmed before implementation:

1. Default currency and display formatting, if the UI requires one in this scope.

## Submission Behavior

The UI MUST disable the submit action while a create-transaction request is in progress and
re-enable it after completion or failure. The backend will not implement idempotency keys or
duplicate-detection infrastructure.

## Project Structure

### Documentation (this feature)

```text
specs/001-record-transaction/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── openapi.yaml
└── spec.md
```

### Source Code (repository root)

```text
src/main/java/com/example/expensetracker/transactions/
├── controller/
├── service/
├── repository/
├── domain/
├── dto/
└── exception/

src/test/java/com/example/expensetracker/transactions/
├── controller/
├── service/
└── repository/

src/main/resources/
└── application.properties
```

**Structure Decision**: Use a package-oriented transaction module inside the single Spring Boot
application. HTTP concerns remain in `controller`, business validation and orchestration in
`service`, persistence in `repository`, and immutable request/response contracts in `dto`.

## Complexity Tracking

No constitution violations require justification. No additional patterns, infrastructure, or
external services are planned.
