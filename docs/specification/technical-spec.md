# Human Resource Management Service — Technical Specification

## 1. Purpose and Status

This document records the current technical foundation of the HRS backend and the target technical approach for the product requirements in [produc-spec.md](./produc-spec.md) and [intent.md](./intent.md).

The current implementation is a Spring Boot REST service with authentication, user and role administration, access permissions, shift configuration, schedule configuration, and schedule-to-shift associations. Employee profiles, employee work-hour records, work-hour update approvals, leave, compensation/tax, rewards/disciplinary actions, and performance summaries are target capabilities; they must not be considered implemented based only on the current schedule and shift APIs.

## 2. Current Technology and Architecture

### 2.1 Technology baseline

The current project uses:

- Java 21 and Spring Boot 4.1.2-SNAPSHOT.
- Spring MVC for REST endpoints.
- Spring Security with stateless JWT authentication.
- Spring Data JPA and Hibernate for persistence.
- PostgreSQL as the configured runtime database.
- Liquibase for schema change management.
- MapStruct for model transformations and Lombok for generated boilerplate.
- Maven Wrapper for builds and tests.

The exact dependency versions and build configuration are maintained in [`pom.xml`](../../pom.xml).

### 2.2 Application layers

The existing application follows this general request path:

```text
HTTP request/response model
    -> REST controller
    -> mapper
    -> domain DTO and service interface
    -> service implementation
    -> repository/specification
    -> JPA entity
    -> PostgreSQL
```

Controllers should handle HTTP concerns and validation; services should own business rules and transaction boundaries; repositories should own persistence queries. New HR capabilities should follow these existing layers and use typed request/response models rather than exposing JPA entities directly.

### 2.3 Existing API conventions

- Existing APIs are rooted under `/api`.
- Controllers commonly return a `ResponseModel<T>` envelope containing response time, data, message, and error fields.
- Collection endpoints commonly use `POST /list` with a `PaginationRequest` containing page, page size, filters, and sorting.
- The pagination conversion accepts page `0` as the first page and converts positive page values from one-based to Spring Data's zero-based indexing.
- Validation uses Jakarta Bean Validation and create/update validation groups.

These are current conventions, not a fully consistent formal API contract. New endpoints should use the existing envelope and pagination behavior unless a deliberate API-wide standardization is approved. Avoid introducing a different response or paging convention for only one HR domain.

### 2.4 Existing API areas

The current controller surface includes:

| Area | Existing base path | Current responsibility |
| --- | --- | --- |
| Authentication | `/api/auth` | Login, token refresh, logout, and role lookup |
| Users | `/api/user` | User account management and role assignment |
| Roles and permissions | `/api/role`, `/api/permission`, `/api/access`, `/api/role-access` | Role, permission, and route-access administration |
| Shift configuration | `/api/shift` | Shift definitions, types, and tolerances |
| Schedule configuration | `/api/schedules`, `/api/schedule-shift` | Schedule definitions and associations between schedules and shifts |
| Upload tracking | `/api/upload`, `/api/role-access` upload routes | Upload headers and role-access spreadsheet processing |

`ScheduleModel` and `ScheduleShiftModel` describe schedule/shift configuration. They are not employee work-hour records or evidence that employee assignments, work-hour adjustments, or their approvals are implemented.

## 3. Target Domain Architecture

### 3.1 Domain boundaries

Implement HR capabilities as domain modules using the current controller, domain/service, mapper, and repository layering. The logical areas are:

- **Employee:** employee profile and its association with a login account, if the employee uses self-service.
- **Schedule and work hours:** schedule definitions, employee assignments, recorded work hours, and employee-submitted update requests.
- **Leave:** leave requests, decisions, and absences.
- **Compensation and tax:** restricted compensation and tax-related records.
- **Employee history:** rewards and disciplinary records with restricted access.
- **Performance:** read-oriented summaries derived from explicitly identified source records and reporting periods.

Keep login accounts (`sys_user`) distinct from employee profiles. The current user model represents an account, not a complete employee record. Self-service must resolve the employee identity from a verified account-to-employee association; it must not trust an employee ID supplied by the request as proof of ownership. The association cardinality and account lifecycle rules remain to be decided.

### 3.2 Logical data model

The following are logical responsibilities, not finalized database table or column definitions:

| Concept | Responsibility | Current status |
| --- | --- | --- |
| Employee profile | Employment-related identity and profile information | Not present as a dedicated model in the current API baseline |
| Account-to-employee association | Maps an authenticated account to its employee profile for self-service | Not established by the current user model |
| Schedule and shift configuration | Defines reusable schedules, shifts, and their rotation/association | Partially present as `t_schedule`, `t_schedule_shift`, and shift models |
| Employee schedule assignment | Associates an employee with a schedule for a defined period | Not represented by the current schedule configuration models |
| Work-hour record | Stores the accepted work-hour information for an employee and period | Not present in the current API baseline |
| Work-hour update request | Stores proposed changes, requester, current workflow state, and supporting evidence reference | Target capability |
| Approval decision | Records approval stage, actor, decision, time, and optional reason | Target capability |
| Supporting document metadata | Identifies the approved evidence attached to an exceptional work-hour request | Target capability; storage and approval verification are undecided |
| Leave, compensation/tax, reward/discipline records | Stores the records described in the product specification with domain-specific access | Target capability |

Continue the existing practice of managing schema changes with Liquibase and keeping Hibernate schema generation disabled in runtime environments. New tables, constraints, and indexes must be introduced through reviewed changesets included by the master changelog. Existing table prefixes (`sys_`, `r_`, `t_`, and `u_`) can guide naming, but the prefix for each new domain table should follow the repository's existing conventions and be documented in its migration.

## 4. Work-Hour Update and Approval Design

This workflow implements PR-SCH-03 through PR-SCH-06 in the product specification.

### 4.1 Request processing

An employee-submitted work-hour update must be a separate request; it must not directly mutate the accepted work-hour record.

The request lifecycle is:

```text
Submitted
   -> Pending Manager
       -> Rejected
       -> Pending HR Administrator
           -> Rejected
           -> Approved and applied
```

The system must enforce the following transitions:

1. The authenticated employee may submit a request only for their own work-hour record.
2. Submission creates a pending Manager review. It does not update accepted work hours.
3. An authorized Manager for the employee's permitted scope may approve or reject at this stage.
4. Manager approval advances the request to pending HR Administrator review; it does not apply the proposed hours.
5. An authorized HR Administrator may approve or reject only after Manager approval.
6. Final HR Administrator approval applies the proposed work-hour update and marks the request approved as one atomic operation.
7. Rejection at either stage records the decision and ends the workflow without changing the accepted work-hour record.
8. Each decision records the acting account, stage, outcome, timestamp, and any supplied reason. The employee can view the request status and its decisions, subject to authorization.

The service must reject invalid state transitions, duplicate decisions, decisions by the requester where not permitted, and decisions by users outside the relevant employee scope. Each decision endpoint must re-check the current state when persisting the decision to prevent concurrent requests from bypassing the sequence.

### 4.2 Validation exceptions and evidence

Configured work-hour validation remains the default. An exceptional value outside those rules may be submitted only with supporting evidence that satisfies the organization's definition of an approved document. The request must retain a durable association with that evidence and enough metadata to identify and verify it.

Providing a document must not itself count as Manager or HR Administrator approval. A documented exception still follows the complete Manager-then-HR workflow. Missing, invalid, o**PR-SCH-03 — Validate schedule data**r unverifiable evidence must not be treated as an approved exception.

The organization must decide how evidence is approved and stored (for example, controlled document storage versus a separately managed attachment service), accepted file types and size limits, retention, and who can view/download it. Until those decisions are made, do not assume that the existing spreadsheet upload feature is suitable for sensitive work-hour evidence.

### 4.3 Transaction and concurrency requirements

- Apply the final decision and the accepted work-hour update in one database transaction.
- Preserve the original value and the final approved value through the request/decision history or an equivalent audit mechanism.
- Prevent simultaneous decisions or stale updates from applying more than once. Use a version/state check or equivalent concurrency control.
- Ensure that a failed update rolls back the final approval state so that a request cannot appear approved while the work-hour change was not saved.
- Define duplicate-submission and resubmission behavior as an organization/product policy before implementation.

## 5. API and Service Design Requirements

- Keep controller classes thin; put authorization-sensitive business decisions and workflow transitions in services.
- Use request DTOs with explicit validation. Never bind client input directly to persistence entities.
- Derive the acting user from the authenticated security context. Do not accept the approver identity or employee ownership identity as trusted request-body values.
- Keep employee self-service operations separate from administrator CRUD operations, even if they ultimately use shared domain services.
- Restrict list, detail, and export queries by the user's employee/team scope before returning data. Route permission alone is not sufficient for record-level authorization.
- Return stable request identifiers and current workflow status for work-hour update requests. Reject illegal transitions with the repository's standard error response and without side effects.
- Keep approval actions explicit; a generic update operation must not be able to set an approval status or overwrite accepted work hours.
- Use paginated/filterable responses for potentially large collections, following the existing pagination contract unless it is formally changed.
- Do not include salary, tax, disciplinary, supporting-document, or other sensitive fields in broad employee responses unless the caller is explicitly authorized.
- Keep performance summaries read-oriented and report their source data and reporting period; do not imply an unapproved performance formula.

Before creating permissions for new protected routes, add corresponding access and role-access records through an appropriate Liquibase changeset or approved administrative process. Existing authorization checks route/method permissions; domain-level employee/team scope must also be enforced in application logic.

## 6. Security and Privacy

### 6.1 Current security foundation

The current service is configured as stateless and uses a custom JWT authentication filter. The filter accepts a token from the configured authentication cookie or the `Authorization` header. Dynamic route authorization looks up permissions by role and HTTP method, then matches configured access paths to the request URI. Password encoding uses BCrypt.

The authorization design is based on route permissions and a role claim. It does not, by itself, enforce whether an employee belongs to a manager's team or whether a record belongs to the authenticated employee. Every new HR service must add those record-level checks.

### 6.2 Required controls for HR data

- Require authentication and explicit permissions for all protected HR operations.
- Enforce least privilege independently for employee profile, work-hour, leave, salary/tax, rewards/disciplinary, and performance data.
- Enforce self-service ownership and manager/team scope using trusted server-side identity and relationships.
- Restrict supporting-document access to authorized users; do not expose public or guessable document URLs.
- Avoid logging passwords, tokens, tax identifiers, salary values, disciplinary details, or document contents.
- Externalize database credentials, signing keys, and environment-specific configuration; do not use development secrets in shared or deployed environments.
- Apply transport security and secure cookie settings in deployed environments.
- Define data retention, correction, export, and deletion rules in accordance with applicable organizational and regulatory requirements.

## 7. Persistence, Migrations, and Transactions

- PostgreSQL is the configured production-style database. JPA/Hibernate maps entities to the existing schema, with Hibernate DDL auto-generation disabled.
- Liquibase changelogs are under `src/main/resources/changelog/`; the master changelog is `db.changelog.master.xml`.
- Existing model audit fields are populated from the Spring Security context on persist/update. New records requiring workflow history should record each decision explicitly rather than relying only on the entity's latest `updatedBy` value.
- Service operations that mutate related records should use transactions, especially approval decisions and final work-hour application.
- Define database constraints for required relationships, uniqueness, valid state values, and referential integrity; do not rely solely on controller validation.
- Use migrations to evolve production schemas and verify them against PostgreSQL, not only the in-memory test database.

**Migration configuration caveat:** the checked-in application properties disable Spring Liquibase and reference a changelog resource name that differs from the actual master changelog filename. Docker Compose runs a separate Liquibase container before the app. Before relying on automatic application migrations, reconcile the configured resource path, enablement, and deployment ownership so that exactly one migration mechanism is authoritative.

## 8. Error Handling and Observability

- Use the common response envelope consistently for success and failure responses.
- Map validation failures, missing resources, authentication failures, authorization failures, and unexpected server errors to appropriate HTTP status codes.
- Do not return stack traces, SQL details, secrets, or sensitive record contents to clients.
- Log request correlation information and workflow transitions, but exclude sensitive payloads and credentials.
- Record enough non-sensitive operational context to diagnose migration failures, rejected workflow transitions, and failed transactions.
- Define health/readiness behavior and operational alerting before production deployment; no service-level objective is specified in the product requirements yet.

## 9. Testing Strategy

Follow the existing Maven test setup and add focused tests for each new domain:

- **Unit tests:** validation rules, ownership/scope checks, workflow transitions, and rejection behavior.
- **Repository tests:** mappings, relationships, constraints, and filtering for each new entity.
- **Controller/API tests:** request validation, response shape, status codes, and denied access.
- **Workflow integration tests:** employee submission, Manager approval, HR Administrator approval, evidence handling, rejection at either stage, and atomic persistence/rollback.
- **Security tests:** own-record access, manager employee-scope access, sensitive-field isolation, and role/path permissions.
- **PostgreSQL migration tests:** verify Liquibase changesets and database constraints against PostgreSQL-compatible behavior.

The current test configuration uses in-memory H2 with Hibernate `create-drop` and Liquibase disabled. Those tests are useful for fast tests but do not validate production migrations or all PostgreSQL behavior; add or run PostgreSQL-backed verification for schema changes and critical transactional behavior.

## 10. Build and Deployment

The current Dockerfile builds a Java 21 application JAR and runs it in a Java 21 runtime image as a non-root user. Docker Compose defines PostgreSQL, a one-shot Liquibase migration service, and the application container.

Deployment configuration must:

- Supply datasource credentials, JWT signing keys, CORS origins, and cookie settings through environment-specific secret/configuration mechanisms.
- Keep database migration ownership explicit and ensure the application starts only after required migrations complete.
- Configure production CORS origins and secure cookie/HTTPS behavior for the actual client deployment.
- Avoid shipping development credentials or relying on local defaults.
- Provide operational health checks, backups, and tested restore procedures for employee data.

## 11. Technical Decisions Still Required

The following decisions are not determined by the current code or product specification:

- Employee profile fields, account-to-employee mapping cardinality, and employee lifecycle.
- Representation of planned schedules versus recorded/actual work hours, including time zone and overnight shifts.
- Manager-to-team relationship source and how delegated or temporary approvers are authorized.
- Work-hour evidence storage, document approval verification, retention, download authorization, and malware scanning.
- Request amendment, cancellation, resubmission, stale-record, and duplicate-submission policies.
- Leave entitlement/balance calculation and leave approval policy.
- Compensation history/effective dating, currencies, tax fields, and jurisdictional integration boundaries.
- Reward and disciplinary categories and access/retention rules.
- Performance summary sources, formulas, aggregation, and refresh strategy.
- API versioning and whether to standardize existing response and pagination conventions.
- Production availability, recovery, retention, and performance targets.