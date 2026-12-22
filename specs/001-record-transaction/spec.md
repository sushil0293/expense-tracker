# Feature Specification: Record a Transaction

**Feature Branch**: `001-record-transaction`

**Created**: 2026-12-09

**Status**: Ready for planning

**Input**: User description: "Create a specification for the first Expense Tracker feature: Record a Transaction. The application must allow a user to record both income and expense transactions. Keep the initial scope small. Focus only on recording an income or expense, amount, category, transaction date, optional description, and basic validation to prevent invalid transaction data. Do not add editing, deleting, budgets, recurring transactions, authentication, or reports."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Record an Expense (Priority: P1)

A user enters an expense with a positive amount, category, and transaction date, and optionally
adds a description. The transaction is saved and confirmation is shown with the recorded details.

**Why this priority**: Expense recording is the primary starting activity for an expense tracker
and must deliver value before broader reporting or analysis features exist.

**Independent Test**: Enter and save one valid expense, then verify that its type, amount,
category, date, and optional description are presented as recorded.

**Acceptance Scenarios**:

1. **Given** the user is recording a transaction, **When** the user chooses expense and enters
   valid amount, category, and date, **Then** the transaction is saved and confirmation is shown.
2. **Given** the user enters an expense, **When** the optional description is omitted, **Then** the
   transaction is saved without a description.
3. **Given** a required field is missing or invalid, **When** the user submits the transaction,
   **Then** the transaction is not saved and the user receives a clear explanation.

---

### User Story 2 - Record Income (Priority: P2)

A user enters income with a positive amount, category, and transaction date, and optionally adds
a description. The transaction is saved and confirmation is shown with the recorded details.

**Why this priority**: Income recording establishes both sides of personal transaction tracking
and completes the minimum useful transaction workflow.

**Independent Test**: Enter and save one valid income transaction, then verify that its type,
amount, category, date, and optional description are presented as recorded.

**Acceptance Scenarios**:

1. **Given** the user is recording a transaction, **When** the user chooses income and enters
   valid amount, category, and date, **Then** the transaction is saved and confirmation is shown.
2. **Given** the user enters income, **When** the optional description is omitted, **Then** the
   transaction is saved without a description.

---

### Edge Cases

- The amount is zero, negative, blank, or not numeric.
- The category is blank, unknown, or is not valid for the selected transaction type.
- An expense uses one of `FOOD`, `TRANSPORT`, `HOUSING`, `UTILITIES`, `HEALTH`,
  `ENTERTAINMENT`, or `SHOPPING`; an income uses `SALARY`, `FREELANCE`, or `OTHER`.
  `OTHER` is valid for both transaction types.
- The transaction date is blank, malformed, or later than the current date.
- The description exceeds 500 characters, contains only whitespace, or has surrounding whitespace.
- The submit action is activated repeatedly while a transaction request is in progress.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST allow a user to record a transaction as income or expense.
- **FR-002**: The system MUST require a positive amount for every transaction.
- **FR-003**: The amount MUST represent monetary values without unacceptable rounding or precision loss.
- **FR-004**: The system MUST require a category selected from the predefined category list.
- **FR-005**: The system MUST reject categories that are not valid for the selected transaction type:
  expense-only categories are `FOOD`, `TRANSPORT`, `HOUSING`, `UTILITIES`, `HEALTH`,
  `ENTERTAINMENT`, and `SHOPPING`; income-only categories are `SALARY` and `FREELANCE`; `OTHER`
  is valid for both income and expense.
- **FR-006**: The system MUST allow a transaction type of income or expense and preserve that type
  as separate from the positive amount.
- **FR-007**: The system MUST require a valid transaction date that is not later than the current date.
- **FR-008**: The system MUST accept an optional description with a maximum of 500 characters.
- **FR-009**: The system MUST trim surrounding whitespace from a description and store an omitted
  or blank description as null.
- **FR-010**: The system MUST reject a transaction if required fields are missing or invalid.
- **FR-011**: The system MUST not save a transaction that is missing the type, amount, category, or date.
- **FR-012**: The system MUST show clear, field-specific feedback when validation fails.
- **FR-013**: The system MUST show confirmation after a valid transaction is recorded.
- **FR-014**: The client/UI MUST disable the submit action while a transaction request is in progress
  and prevent repeated submissions from that action until the request completes.
- **FR-015**: The system MUST NOT introduce backend idempotency keys or duplicate-detection infrastructure
  for this feature.
- **FR-016**: The system MUST NOT provide editing, deletion, budgeting, recurring transactions,
  authentication, or report generation within this feature.

### Key Entities *(include if feature involves data)*

- **Transaction**: A single recorded income or expense. Attributes are type, positive amount,
  category, transaction date, and optional trimmed description stored as null when omitted or blank.
- **Category**: A predefined label with a transaction-type applicability rule. Expense-only,
  income-only, and shared `OTHER` categories are listed in FR-005.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: At least 95% of first-time users can record a valid income or expense transaction
  on the first attempt without assistance.
- **SC-002**: 100% of submissions with missing or invalid required fields are rejected and never
  recorded.
- **SC-003**: Users receive confirmation or field-specific validation feedback immediately after
  submitting a transaction.
- **SC-004**: In usability review, at least 90% of participants can correctly identify whether
  they recorded an income or expense and retrieve the recorded details from confirmation.

## Assumptions

- The application is used by one non-authenticated user in this initial scope.
- Currency is outside this feature's stated scope; the amount is a positive monetary value in the
  application's assumed single default currency.
- The existing predefined category identifiers are fixed for this feature: `FOOD`, `TRANSPORT`,
  `HOUSING`, `UTILITIES`, `HEALTH`, `ENTERTAINMENT`, `SHOPPING`, `SALARY`, `FREELANCE`, and `OTHER`.
- The UI disables submission during an active request; no backend duplicate-suppression mechanism
  is assumed.
