# Human Resource Management Service — Requirements

## 1. Purpose

This document is the implementation-oriented requirements baseline for the HRS backend. It combines the product intent in [intent.md](./intent.md) and product behavior in [produc-spec.md](./produc-spec.md), and identifies the capabilities already provided by the current services.

Requirements marked **Implemented** are evidenced by controller/service/repository code in this repository. **Partial** requirements have supporting infrastructure or configuration but do not satisfy the complete requirement. **Target** requirements are required product behavior but are not implemented or are not evidenced by dedicated domain code.

## 2. Implementation Baseline

The existing implementation provides:

- JWT login, token refresh, logout, and role lookup.
- User account CRUD, password update, role assignment, and user role lookup.
- Role, permission, access, and role-access administration.
- Spreadsheet upload and processing for role-access data.
- Shift, shift-type, and shift-tolerance CRUD and filtered pagination.
- Schedule and schedule-to-shift CRUD, retrieval, and filtered pagination.
- Common `ResponseModel<T>` and paginated list responses.
- Liquibase changelogs for the account and schedule/shift data model.

The implementation does not yet provide dedicated employee profiles, employee schedule assignments, work-hour records or approvals, leave, compensation/tax, reward/disciplinary, or performance-summary domains.

## 3. Functional Requirements

### 3.1 Authentication and account management

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-AUTH-01 | The service must authenticate valid credentials and issue an authenticated session representation using its configured JWT mechanism. | Implemented | PR-SEC-01 |
| REQ-AUTH-02 | The service must support token refresh and logout. | Implemented | PR-SEC-01 |
| REQ-AUTH-03 | Protected operations must require an authenticated user and must not execute when authentication or authorization fails. | Partial | PR-SEC-01 |
| REQ-AUTH-04 | The service must allow authorized administrators to create, retrieve, update, and deactivate or delete user accounts according to existing account policies. | Partial | PR-EMP-01 |
| REQ-AUTH-05 | Passwords must be stored encoded and must never be returned in API responses or logged in plain text. | Implemented | PR-SEC-01 |
| REQ-AUTH-06 | An authorized administrator must be able to assign roles to an account and retrieve the account's roles. | Implemented | PR-SEC-01 |

**Acceptance:** successful login uses valid credentials; invalid credentials are denied; refresh/logout behave consistently; account and role operations require authorization; passwords are not exposed.

### 3.2 Roles, permissions, and route access

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-ACC-01 | The service must provide CRUD operations for roles. | Implemented | PR-SEC-01 |
| REQ-ACC-02 | The service must provide CRUD operations for permissions and route access definitions. | Implemented | PR-SEC-01 |
| REQ-ACC-03 | The service must allow authorized administrators to assign and retrieve role-access mappings. | Implemented | PR-SEC-01 |
| REQ-ACC-04 | Dynamic route authorization must match the authenticated role and HTTP method to configured access paths. | Implemented | PR-SEC-01 |
| REQ-ACC-05 | Route permission must be supplemented by domain-level record, ownership, and team-scope checks for protected HR data. | Target | PR-SEC-01, PR-DAT-01 |
| REQ-ACC-06 | System-administrator access must not imply access to employee salary, tax, leave, disciplinary, or other protected business records. | Target | PR-SEC-01 |
| REQ-ACC-07 | Denied operations must not modify persistent data and must use the standard error response. | Partial | PR-SEC-01 |

**Acceptance:** role, permission, access, and role-access changes persist and can be listed; a caller without required route or domain permission receives denial without a side effect.

### 3.3 Employee records

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-EMP-01 | The service must maintain a dedicated employee profile and its employment lifecycle. | Target | PR-EMP-01 |
| REQ-EMP-02 | An authorized HR administrator must be able to create and update employee profiles. | Target | PR-EMP-01 |
| REQ-EMP-03 | An authorized user must be able to retrieve employee profiles permitted by their role and record scope. | Target | PR-EMP-02 |
| REQ-EMP-04 | Employee input must be validated before persistence; invalid updates must not partially overwrite or discard existing data. | Target | PR-EMP-03 |
| REQ-EMP-05 | A login account used for self-service must be associated with at most the employee identity permitted by the organization's account policy. | Target | PR-EMP-02 |
| REQ-EMP-06 | Employee profiles must not expose restricted salary, tax, leave, reward, disciplinary, or document fields unless explicitly authorized. | Target | PR-EMP-02, PR-SEC-02 |

**Acceptance:** employee CRUD is scoped and validated; broad employee responses exclude unauthorized sensitive fields; self-service derives ownership from the authenticated account.

### 3.4 Shift and schedule configuration

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-SCH-01 | The service must provide CRUD and paginated retrieval for shift definitions. | Implemented | PR-SCH-01 |
| REQ-SCH-02 | The service must provide CRUD and paginated retrieval for shift types and shift tolerances. | Implemented | PR-SCH-01 |
| REQ-SCH-03 | The service must provide CRUD, detail retrieval, and paginated retrieval for reusable schedules. | Implemented | PR-SCH-01 |
| REQ-SCH-04 | The service must provide CRUD, detail retrieval, and paginated retrieval for schedule-to-shift associations. | Implemented | PR-SCH-01 |
| REQ-SCH-05 | Schedule and shift input must use validation groups and must reject invalid creates or updates. | Partial | PR-SCH-03, PR-DAT-01 |
| REQ-SCH-06 | Schedule-to-shift associations must reference existing schedules and shifts and must preserve database referential integrity. | Implemented | PR-SCH-01 |
| REQ-SCH-07 | A schedule/shift configuration change must use the current actor and mutation metadata. | Implemented | PR-AUD-01 |

**Acceptance:** valid shift, tolerance, schedule, and association records can be created, listed, retrieved, updated, and deleted; invalid IDs and invalid input are reported.

### 3.5 Employee schedule assignments and work hours

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-WRK-01 | The service must associate employees with schedules for defined periods. | Target | PR-SCH-01 |
| REQ-WRK-02 | The service must record and retrieve accepted employee work hours for an employee and work period. | Target | PR-SCH-02 |
| REQ-WRK-03 | The service must reject work-hour data outside configured rules unless an approved supporting document is durably linked to the update request. | Target | PR-SCH-03 |
| REQ-WRK-04 | Missing, invalid, unverifiable, or unauthorized supporting evidence must not create an exception. | Target | PR-SCH-03 |
| REQ-WRK-05 | An employee must be able to submit an update request only for their own work-hour record. | Target | PR-SCH-04 |
| REQ-WRK-06 | Submission must create a pending Manager decision and must not modify accepted work hours. | Target | PR-SCH-04, PR-SCH-05 |
| REQ-WRK-07 | An authorized Manager with scope for the employee must approve or reject the request at stage one. | Target | PR-SCH-05 |
| REQ-WRK-08 | Manager approval must advance the request to pending HR Administrator review only; it must not apply work hours. | Target | PR-SCH-05 |
| REQ-WRK-09 | Only an authorized HR Administrator may give the final decision after Manager approval. | Target | PR-SCH-05 |
| REQ-WRK-10 | Final HR Administrator approval must apply the work-hour update and final request state in one transaction. | Target | PR-SCH-05 |
| REQ-WRK-11 | Rejection at either stage must record the actor, stage, outcome, timestamp, and reason if supplied, end the workflow, and leave accepted work hours unchanged. | Target | PR-SCH-06 |
| REQ-WRK-12 | The employee and other authorized viewers must be able to retrieve request status and complete decisions. | Target | PR-SCH-06 |
| REQ-WRK-13 | Illegal transitions, duplicate decisions, stale concurrent decisions, and decisions outside employee scope must be rejected without side effects. | Target | PR-SCH-05, PR-SCH-06 |

**Acceptance:** submission does not mutate saved hours; Manager then HR Administrator approval is mandatory; both rejection stages preserve existing hours; evidence is mandatory for exceptional values; concurrent decisions cannot apply twice.

### 3.6 Leave and absence

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-LVE-01 | An employee or authorized representative must be able to submit a leave request with employee and requested period. | Target | PR-LVE-01 |
| REQ-LVE-02 | An authorized reviewer must be able to retrieve pending requests and record approval or rejection. | Target | PR-LVE-02 |
| REQ-LVE-03 | Unauthorized users must not decide a leave request. | Target | PR-LVE-02 |
| REQ-LVE-04 | Request status and decision history must be retrievable by the requester and authorized HR users. | Target | PR-LVE-03 |
| REQ-LVE-05 | An authorized user must be able to record and retrieve an absence not represented by a leave request. | Target | PR-LVE-04 |
| REQ-LVE-06 | A rejected request must remain a rejected request and must not become an approved absence. | Target | PR-LVE-02 |

**Acceptance:** valid requests store initial status and period; authorized decisions update status once; decision history remains retrievable; independent absences are supported.

### 3.7 Compensation and tax

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-CMP-01 | Explicitly authorized HR users must be able to create, update, and retrieve employee salary records. | Target | PR-CMP-01 |
| REQ-CMP-02 | The service must maintain employee tax-related records required by configured organizational processes. | Target | PR-CMP-02 |
| REQ-CMP-03 | Compensation and tax data must not be returned or changed without explicit relevant authorization. | Target | PR-CMP-03 |
| REQ-CMP-04 | Salary and tax input must be validated using organization-configured rules. | Target | PR-CMP-02 |
| REQ-CMP-05 | The service must not calculate statutory tax or tax liability unless statutory calculation is separately specified. | Target | PR-CMP-02 |

**Acceptance:** authorized compensation/tax operations succeed; unauthorized broad employee responses do not disclose fields; required fields and effective values are validated.

### 3.8 Rewards and disciplinary actions

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-RWD-01 | An appropriately authorized user must be able to record and retrieve employee rewards. | Target | PR-RWD-01 |
| REQ-RWD-02 | An appropriately authorized user must be able to record and retrieve disciplinary actions. | Target | PR-RWD-02 |
| REQ-RWD-03 | Rewards and disciplinary records must require separate domain permissions and must not be exposed together in general employee responses without authorization. | Target | PR-RWD-03 |
| REQ-RWD-04 | Material reward or disciplinary changes must retain actor identity and change time where audit information is available. | Target | PR-RWD-03, PR-AUD-01 |

**Acceptance:** category and employee association are valid; unauthorized access is denied; change history identifies actor and time.

### 3.9 Performance summaries

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-PER-01 | An authorized HR user or manager must be able to retrieve a performance summary only within the permitted employee scope. | Target | PR-PER-01 |
| REQ-PER-02 | A summary must identify the reporting period and the source or availability of the recorded data used. | Target | PR-PER-02 |
| REQ-PER-03 | Missing or unsupported data must be reported as unavailable, not as a measured result. | Target | PR-PER-02 |
| REQ-PER-04 | The service must not introduce an unapproved performance formula or automated employment decision. | Target | PR-PER-02 |

**Acceptance:** summary requests require scope authorization and return period and source availability; missing data is not silently scored.

## 4. Cross-Cutting Requirements

| ID | Requirement | Status | Source |
| --- | --- | --- | --- |
| REQ-X-01 | All protected operations must require authentication and explicit route and domain authorization. | Partial | PR-SEC-01 |
| REQ-X-02 | Responses must include only fields and records permitted for the current user and operation. | Partial | PR-SEC-02 |
| REQ-X-03 | Incoming request DTOs must be validated, and invalid input must be rejected before persistence. | Partial | PR-DAT-01 |
| REQ-X-04 | Errors must consistently distinguish validation failure, missing resources, authentication failure, authorization failure, and server failure without leaking sensitive details or stack traces. | Partial | PR-DAT-01 |
| REQ-X-05 | Material state changes and decision workflows must preserve actor and timestamp audit information. | Partial | PR-AUD-01 |
| REQ-X-06 | APIs must use the existing response envelope and one documented paginated list convention, or an approved migration to a standard convention. | Partial | PR-API-01 |
| REQ-X-07 | Mutating operations that affect related records or workflow decisions must use transactions. | Partial | PR-AUD-01 |
| REQ-X-08 | Database schema changes must be delivered by reviewed Liquibase changesets included by the master changelog. | Implemented | Technical spec section 7 |
| REQ-X-09 | Secrets, passwords, tokens, and sensitive record values must not be exposed in logs or development configuration. | Partial | PR-SEC-01 |
| REQ-X-10 | Supporting documents for sensitive HR workflows must use authorized controlled storage and must not be exposed through public or guessable URLs. | Target | PR-SCH-03 |

## 5. API Requirements

- REST endpoints must reside under `/api` and use typed HTTP request/response models rather than binding directly to JPA entities.
- Collection operations must support the existing pagination/filter request shape unless the API convention is formally changed.
- Controllers must remain thin; services must enforce authorization-sensitive business rules and workflow state transitions.
- The authenticated account must be derived from the security context. Employee ownership and approver identity must not be accepted as trusted request-body fields.
- Every protected endpoint must be mapped to the access/role-access model and must have both route and record-level authorization checks where applicable.
- A missing resource must not be confused with a successful `null` response.
- Generic update operations must not set workflow status or approve sensitive requests.

## 6. Persistence and Migration Requirements

- PostgreSQL is the target production database; JPA entities must be backed by Liquibase-managed schema.
- Runtime Hibernate DDL generation must remain disabled.
- Required relationships, states, uniqueness constraints, and referential integrity must be represented by database constraints in addition to application validation.
- Work-hour final approval and accepted-hour mutation must be committed atomically.
- Request decisions must use state/version or equivalent concurrency control.
- Liquibase enablement and migration ownership must have one authoritative deployment mechanism.

## 7. Security and Privacy Requirements

- Use least-privilege, explicit permissions for employee, work-hour, leave, compensation/tax, reward/disciplinary, document, and performance operations.
- Enforce employee self-service ownership and manager/team scope in application services.
- Do not log passwords, JWT values, salary, tax identifiers, disciplinary details, or document contents.
- Production deployments must externalize credentials and signing keys and configure secure HTTPS and cookie behavior.
- Password and secret values committed for local development must not be reused in deployed environments.
- Sensitive document access and data retention/export/deletion behavior require organization-specific policy decisions before implementation.

## 8. Non-Functional Requirements

| ID | Requirement | Target |
| --- | --- | --- |
| NFR-REL-01 | Mutations affecting a workflow and its resulting record must be atomic. | A rejected transaction leaves no partially applied state. |
| NFR-REL-02 | Concurrent approvals for the same request must not apply twice or bypass workflow state. | Exactly one valid decision transition persists. |
| NFR-SEC-01 | Sensitive operations must fail closed when route permission or record scope cannot be established. | No sensitive data or mutation on unresolved authorization. |
| NFR-OBS-01 | Operational logs must include enough correlation and workflow context to diagnose failures without sensitive payloads. | Correlation ID plus non-sensitive transition context. |
| NFR-MAIN-01 | New HR domains must follow controller/domain service/mapper/repository/entity layering and typed DTOs. | Buildable, testable domain modules consistent with the existing application. |
| NFR-COMP-01 | The application must build and pass its existing Maven test suite before change delivery. | `./mvnw clean test` succeeds. |

## 9. Policy Decisions Required Before Target Implementation

| Area | Decisions required |
| --- | --- |
| Employee | Required fields and identifiers, lifecycle states, account-to-employee cardinality, and employee/team relationships |
| Schedule/work hours | Work-hour units, overtime rules, time zone/overnight behavior, manager scope, evidence storage and approval, duplicate/cancellation/resubmission policy |
| Leave | Leave types, balances, eligibility, approval chain, cancellation, and independent absence policy |
| Compensation/tax | Effective dating, currencies, required tax fields, statutory boundaries, retention, and authorized roles |
| Rewards/disciplinary | Categories, required evidence, visibility, approvals, and retention |
| Performance | Source records, reporting periods, metrics, aggregation, refresh, and whether summaries are descriptive only |
| Operations | Audit/data retention, privacy obligations, backups and restore, API versioning, health/readiness, and availability targets |

Until these decisions exist, target domains must use policy-neutral/configurable behavior and must not encode assumptions.

## 10. Verification Requirements

- Unit tests must cover validation, ownership/scope checks, state transitions, evidence rules, and rejection behavior.
- Repository tests must cover mappings, constraints, relationships, and record filtering.
- Controller/API tests must cover request validation, response shape, status codes, and denied access.
- Workflow integration tests must cover employee submission, Manager approval, HR Administrator approval, rejection at each stage, evidence handling, and rollback.
- Security tests must cover account self-service, manager employee scope, role/path permissions, and sensitive-field isolation.
- PostgreSQL-backed migration tests must verify Liquibase changesets and constraints; existing H2 tests must not be the sole verification of migration behavior.