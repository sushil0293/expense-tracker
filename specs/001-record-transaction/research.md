# Phase 0: Research

## Decision: Money representation

**Decision**: Use `java.math.BigDecimal` in application data and `DECIMAL(19, 2)` in persistence.
Accept at most two decimal places and reject null, zero, negative, NaN, infinite, or malformed
values.

**Rationale**: Decimal types avoid binary floating-point rounding and provide a database-compatible
precision suitable for basic expense tracking.

**Alternatives considered**:
- `double` or `float`: rejected because of rounding risk.
- Integer minor units: valid but less convenient for current JSON and domain requirements.

## Decision: API shape

**Decision**: Expose `POST /api/v1/transactions` for creation only. Return `201 Created` with
one transaction response body. Return `400 Bad Request` with field-specific errors for validation
failures.

**Rationale**: This directly supports the one approved workflow and avoids out-of-scope read,
update, delete, reporting, or listing operations.

**Alternatives considered**:
- Separate income and expense endpoints: rejected because transaction type is a normal field and
  separate endpoints would duplicate logic.
- Async processing: rejected because there is no requirement for long-running work.

## Decision: Category handling

**Decision**: Store category as an enum-backed string and validate it against a predefined list.
For planning, use `FOOD`, `TRANSPORT`, `HOUSING`, `UTILITIES`, `HEALTH`, `ENTERTAINMENT`,
`SHOPPING`, `SALARY`, `FREELANCE`, and `OTHER`.

Validate category applicability as follows:
- `FOOD`, `TRANSPORT`, `HOUSING`, `UTILITIES`, `HEALTH`, `ENTERTAINMENT`, and `SHOPPING`
  are valid only for `EXPENSE`.
- `SALARY` and `FREELANCE` are valid only for `INCOME`.
- `OTHER` is valid for both `INCOME` and `EXPENSE`.

**Rationale**: The approved specification requires predefined categories and enum-backed validation
is simple and unambiguous. Separating allowed transaction types prevents contradictory records.

**Alternative considered**: Free-text categories: rejected because it conflicts with the selected
clarification.

## Decision: Date handling

**Decision**: Accept an ISO calendar date (`YYYY-MM-DD`) and reject any date after the server's
current date. Store as `LocalDate` in Java.

**Rationale**: ISO dates are unambiguous, and the approved specification rejects future dates.

**Alternatives considered**:
- Full timestamps: unnecessary for a transaction date-only field.
- String dates: rejected because parsing is required and persistence should use a date type.

## Decision: Description handling

**Decision**: Set the description limit to 500 characters. Trim surrounding whitespace before
validation and persistence. Store omitted or blank descriptions as null.

**Rationale**: A bounded text field prevents unreasonable storage growth and the clarified
normalization rule provides consistent storage behavior.

## Decision: Duplicate submissions

**Decision**: Prevent repeated submission in the client/UI by disabling the submit action while
one transaction request is in progress. Do not add backend idempotency keys or duplicate-detection
infrastructure.

**Rationale**: The UI control directly addresses repeated clicks for this feature without adding
backend complexity or introducing a mechanism not required by the specification.

**Alternative considered**: Backend idempotency keys or duplicate detection: rejected as
unnecessary infrastructure for the current scope.

## Decision: Currency

**Decision**: Do not add a currency field or currency conversion in the initial implementation.
The application will document one assumed default currency if currency behavior is later needed.

**Rationale**: The specification does not define multi-currency behavior or a currency field.

**Clarification pending**: Confirm the default currency and display format.
