# Quickstart: Record a Transaction

This guide validates the feature behavior without defining implementation code.

## Prerequisites

- Java 25 installed
- A Spring Boot project scaffold with Spring Web, Spring Validation, Spring Data JPA, and H2
- JUnit 5 and Mockito available for tests

## Validation Scenarios

### 1. Record an expense

Submit a valid expense through `POST /api/v1/transactions` with:

- type: `EXPENSE`
- positive amount with at most two decimal places
- predefined category
- transaction date of today or earlier
- optional description

Expected: `201 Created` and a response containing the saved type, amount, category, date,
description, identifier, and creation timestamp.

### 2. Record income

Repeat the request with type `INCOME` and valid positive amount, category, and date.

Expected: `201 Created` and a response containing the income details.

### 3. Reject invalid amount

Submit zero, negative, blank, malformed, or over-precision amounts.

Expected: `400 Bad Request`; no transaction is persisted; amount validation feedback is returned.

### 4. Reject invalid category

Submit a blank, unknown category or a category incompatible with the selected type.

Examples:
- `SALARY` with `EXPENSE`
- `FOOD` with `INCOME`
- `OTHER` with either `INCOME` or `EXPENSE` is valid

Expected: `400 Bad Request`; no transaction is persisted; category validation feedback is returned.

### 5. Reject invalid date

Submit a blank, malformed, or future date.

Expected: `400 Bad Request`; no transaction is persisted; date validation feedback is returned.

### 6. Normalize optional description

Submit one valid transaction with no description and another valid transaction with a blank or
whitespace-only description.

Expected: Both return `201 Created`; both descriptions are stored and returned as null.

Then submit a valid description with surrounding whitespace.

Expected: The returned and stored description excludes surrounding whitespace.

### 7. Reject overlong description

Submit a description longer than 500 characters after trimming.

Expected: `400 Bad Request`; no transaction is persisted; description validation feedback is returned.

### 8. Prevent repeated submission

Start a valid transaction submission, then activate the submit control again before the request
completes.

Expected: The submit action is disabled or otherwise prevents another submission while the request
is in progress. No idempotency key or backend duplicate-detection behavior is required.

## Automated Test Locations

- Service tests: validate all business rules for success and rejection cases.
- Controller tests: verify status codes and field-specific validation responses.
- Repository/integration tests: verify H2 persistence and decimal/date mapping.
- Use Mockito for isolated service dependencies and JUnit 5 for assertions and test lifecycle.

## Scope Check

The feature must not expose editing, deletion, listing, budgets, recurring transactions,
reports, or authentication behavior.
