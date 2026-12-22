# Tasks: Record a Transaction

**Input**: Design documents from `/specs/001-record-transaction/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/openapi.yaml, quickstart.md

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Initialize the Java 25 Spring Boot application and project structure.

- [X] T001 Create the Maven project structure and root configuration in `pom.xml` for Java 25, Spring Boot, Spring Web, Spring Validation, Spring Data JPA, and H2.
- [X] T002 Create the transaction package directories in `src/main/java/com/example/expensetracker/transactions/` and test package directories in `src/test/java/com/example/expensetracker/transactions/`.
- [X] T003 Configure H2 and JPA application properties in `src/main/resources/application.properties`.
- [X] T004 Create the Spring Boot application entry point in `src/main/java/com/example/expensetracker/ExpenseTrackerApplication.java`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Create shared persistence and error-handling infrastructure required by every story.

**CRITICAL**: No user story work can begin until this phase is complete.

- [ ] T005 Create the `TransactionType` enum for `INCOME` and `EXPENSE` in `src/main/java/com/example/expensetracker/transactions/domain/TransactionType.java`.
- [ ] T006 [P] Create the predefined `TransactionCategory` enum in `src/main/java/com/example/expensetracker/transactions/domain/TransactionCategory.java`, with expense-only, income-only, and shared `OTHER` applicability per `data-model.md: Category`.
- [ ] T007 Create the `Transaction` JPA entity with `id`, `type`, `amount`, `category`, `transactionDate`, `description`, and `createdAt` fields in `src/main/java/com/example/expensetracker/transactions/domain/Transaction.java`, following `data-model.md: Transaction` and `data-model.md: Persistence Mapping`.
- [ ] T008 [P] Create the `TransactionRepository` Spring Data JPA interface in `src/main/java/com/example/expensetracker/transactions/repository/TransactionRepository.java`.
- [ ] T009 [P] Create field-based validation error DTOs in `src/main/java/com/example/expensetracker/transactions/dto/ValidationErrorResponse.java`.
- [ ] T010 Implement a shared REST exception handler in `src/main/java/com/example/expensetracker/transactions/exception/TransactionExceptionHandler.java` that returns `400` field errors for validation failures and `500` for unexpected failures.

**Checkpoint**: Shared application, persistence, category model, and error handling are ready.

---

## Phase 3: User Story 1 - Record an Expense (Priority: P1) MVP

**Goal**: Complete and validate Expense recording before beginning Income implementation.

**Independent Test**: Post a valid expense using an expense-only or `OTHER` category and verify `201` plus persisted confirmation; post invalid expense/category/field combinations and verify `400` with no persistence.

### Tests for User Story 1 (write first, expect initial failure)

- [ ] T011 [P] [US1] Add JUnit 5 and Mockito expense service tests for valid creation, invalid category/type combinations, positive amount, future date, and description normalization in `src/test/java/com/example/expensetracker/transactions/service/TransactionServiceTest.java`, covering `data-model.md: Transaction.amount`, `data-model.md: Transaction.category`, `data-model.md: Transaction.transactionDate`, and `data-model.md: Transaction.description`.
- [ ] T012 [P] [US1] Add expense `POST /api/v1/transactions` controller tests for `201`, `400`, and field-specific error responses in `src/test/java/com/example/expensetracker/transactions/controller/TransactionControllerTest.java`, based on `specs/001-record-transaction/contracts/openapi.yaml`.
- [ ] T013 [P] [US1] Add H2 repository integration tests for expense persistence in `src/test/java/com/example/expensetracker/transactions/repository/TransactionRepositoryIntegrationTest.java`, covering `data-model.md: Transaction.amount`, `data-model.md: Transaction.category`, `data-model.md: Transaction.transactionDate`, `data-model.md: Transaction.description`, and `data-model.md: Transaction.createdAt`.
- [ ] T014 [P] [US1] Add expense category compatibility tests in `src/test/java/com/example/expensetracker/transactions/service/TransactionCategoryTest.java`, following `data-model.md: Category`.
- [ ] T015 [US1] Run the new User Story 1 tests and confirm they fail before implementation for missing expense service/controller behavior.

### Implementation for User Story 1

- [ ] T016 [P] [US1] Create the create-transaction request DTO in `src/main/java/com/example/expensetracker/transactions/dto/CreateTransactionRequest.java` with fields corresponding to `data-model.md: Transaction.type`, `data-model.md: Transaction.amount`, `data-model.md: Transaction.category`, `data-model.md: Transaction.transactionDate`, and `data-model.md: Transaction.description`.
- [ ] T017 [P] [US1] Create the transaction response DTO in `src/main/java/com/example/expensetracker/transactions/dto/TransactionResponse.java` for `data-model.md: Transaction.id`, `data-model.md: Transaction.type`, `data-model.md: Transaction.amount`, `data-model.md: Transaction.category`, `data-model.md: Transaction.transactionDate`, `data-model.md: Transaction.description`, and `data-model.md: Transaction.createdAt`.
- [ ] T018 [US1] Implement the expense behavior in `src/main/java/com/example/expensetracker/transactions/service/TransactionService.java`: validate `data-model.md: Transaction.type`, `data-model.md: Transaction.amount`, `data-model.md: Transaction.category`, and `data-model.md: Transaction.transactionDate`; normalize `data-model.md: Transaction.description`; create the JPA entity; persist it through `TransactionRepository`; and prepare the response DTO.
- [ ] T019 [US1] Implement `POST /api/v1/transactions` in `src/main/java/com/example/expensetracker/transactions/controller/TransactionController.java` and return `201` for success or field-specific `400` responses for validation failures.
- [ ] T020 [US1] Run the expense service, controller, category, and repository tests and fix only failures needed for the Expense MVP.
- [ ] T021 [US1] Run the expense quickstart scenarios in `specs/001-record-transaction/quickstart.md` and stop until the Expense MVP passes independently.

**Checkpoint**: Expense recording is complete and validated before Income work begins.

---

## Phase 4: User Story 2 - Record Income (Priority: P2)

**Goal**: Extend the already validated shared transaction flow to accept Income with income-compatible categories.

**Independent Test**: Post valid income using `SALARY`, `FREELANCE`, or `OTHER` and verify `201` plus persisted values; post income using an expense-only category and verify `400` with no persistence.

**Dependency**: Begin only after the Expense MVP checkpoint (T021) passes.

### Tests for User Story 2 (write first, expect initial failure)

- [ ] T022 [P] [US2] Extend `src/test/java/com/example/expensetracker/transactions/service/TransactionServiceTest.java` with valid income, invalid income-category combinations, and `OTHER` behavior, covering `data-model.md: Transaction.category` and `data-model.md: Transaction.type`.
- [ ] T023 [P] [US2] Extend `src/test/java/com/example/expensetracker/transactions/controller/TransactionControllerTest.java` with income `201` and income-category mismatch `400` responses.
- [ ] T024 [P] [US2] Extend `src/test/java/com/example/expensetracker/transactions/repository/TransactionRepositoryIntegrationTest.java` with income persistence coverage for `data-model.md: Transaction.type`, `data-model.md: Transaction.category`, `data-model.md: Transaction.amount`, and `data-model.md: Transaction.description`.
- [ ] T025 [US2] Run the Income additions and confirm they fail before implementation for missing income behavior.

### Implementation for User Story 2

- [ ] T026 [US2] Extend `src/main/java/com/example/expensetracker/transactions/service/TransactionService.java` to enforce income-only and shared `OTHER` category rules from `data-model.md: Category` and `data-model.md: Transaction.category`, reusing the existing request, entity, repository, and response flow.
- [ ] T027 [US2] Run the complete service, controller, category, and repository test files and fix failures required for Income integration.
- [ ] T028 [US2] Run the income quickstart scenarios and verify both transaction types now work through the unchanged `POST /api/v1/transactions` endpoint.

**Checkpoint**: Expense and Income recording both work through the single create-transaction flow.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Finish minimal validation and documentation checks.

- [ ] T029 [P] Review `specs/001-record-transaction/contracts/openapi.yaml` against the implemented DTOs and update only contract discrepancies, if any.
- [ ] T030 [P] Verify that `specs/001-record-transaction/quickstart.md` documents the in-flight submit guard and that no frontend or backend duplicate-detection implementation is added.
- [ ] T031 Run the complete JUnit 5 test suite and fix remaining failures in `pom.xml`, `src/main/java/`, and `src/test/java/` as needed.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies; can start immediately.
- **Foundational (Phase 2)**: Depends on Setup and blocks every user story.
- **User Story 1 (Phase 3)**: Depends on Foundational and is the required MVP checkpoint.
- **User Story 2 (Phase 4)**: Depends on successful completion and validation of T021; it must not begin before the Expense MVP passes.
- **Polish (Phase 5)**: Depends on both user stories passing.

### Within Each User Story

- Tests are created and confirmed failing before implementation.
- DTO and entity foundations precede service implementation.
- The service precedes the controller.
- Repository integration follows the shared persistence implementation.
- Expense is completed and validated before Income tests or implementation begin.

---

## Parallel Execution Examples

### User Story 1

- T011, T012, T013, and T014 may run in parallel because they are separate test deliverables.
- T016 and T017 may run in parallel because they create separate DTO files.
- T018 precedes T019; the controller depends on the service contract.

### User Story 2

- T022, T023, and T024 may run in parallel because they extend separate existing test files.
- T026 follows the failed Income tests and updates the shared `TransactionService` only.
- No separate income endpoint, DTO, repository, or service implementation is added.

---

## Implementation Strategy

### MVP First (Expense Only)

1. Complete Phase 1 Setup.
2. Complete Phase 2 Foundational infrastructure.
3. Write and confirm failing Expense tests.
4. Implement and validate the Expense MVP.
5. Stop and confirm T021 before starting Income.

### Incremental Delivery

1. Deliver Expense recording as the first independently tested increment.
2. Extend the existing service and tests for Income only after Expense passes.
3. Run the complete test suite and minimal documentation checks.

## Notes

- `[P]` tasks may run in parallel only when they touch independent files and have no dependencies on unfinished tasks.
- `[Story]` labels map tasks to specification user stories.
- All implementation tasks have exact file paths and one primary deliverable.
- `data-model.md` constrained fields are cited where their implementation or test coverage is assigned.
- No shared test-fixture task is included unless later test duplication demonstrates a concrete need.
- The UI in-flight submission requirement remains documentation-only; no frontend implementation or backend duplicate-detection infrastructure is included.
