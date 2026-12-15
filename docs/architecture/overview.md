# Architecture and technical design

**Status:** Proposed  
**Scope:** First web release and the seams needed for later Open Finance integration

## First-slice implementation note

The current code implements the manual-finance slice with unversioned `/api/...` routes; the `/api/v1` outline below remains the target contract for subsequent work. It includes session-based dev login (`/api/dev/login`, `/api/me`), a one-member personal household, BRL accounts, seeded categories, income/expense transactions, monthly dashboard totals, household-scoped queries, Flyway migrations, generated OpenAPI, and pt-BR PWA states. Real OIDC, transfers, running account balances, budgets, cards, reports, invitations, audit events, and Open Finance remain deferred.

## System shape

```mermaid
flowchart LR
  U[Browser or installed PWA] --> FE[React + TypeScript PWA]
  FE --> API[Spring Boot modular monolith]
  API --> PG[(PostgreSQL)]
  API --> AUTH[OIDC identity provider]
  API -. later .-> JOB[Background job runner]
  JOB -. later .-> OF[Banking provider adapter]
  OF -. later .-> BANK[Open Finance institutions]
  API -. later .-> PAY[Payment provider]
```

Start with a single deployable API and PostgreSQL. Keep domain modules separated in code, but do not introduce independent services, a message broker, or a distributed cache until a demonstrated scaling or reliability need warrants them. The first manual-data release can run without a job queue.

## Components and responsibilities

### Web client

- React + TypeScript PWA with Brazilian Portuguese copy and responsive layouts.
- Include a web app manifest, app icons, install prompt/installation guidance where supported, and a service worker that caches only static application assets.
- Keep financial data online-first in the MVP. Do not persist authenticated API responses or transaction data in the service worker cache; show a clear offline state when the API is unavailable.
- Pages: onboarding, dashboard, accounts, transactions, budgets, cards/invoices, reports, household members, and settings.
- Keep calculations and authorization decisions on the server; the client renders API results and form validation.
- Present empty, loading, error, and stale-data states explicitly.

### API modular monolith

Suggested packages/modules:

```text
identity       sign-in integration, user profile, household membership
ledger         accounts, transactions, transfer invariants, balance views
planning       categories and budgets
cards          card configuration and invoice grouping
analytics      dashboard and reports from authorized ledger queries
privacy        export and deletion requests
integrations   provider-neutral Open Finance contracts (later)
saas           plans, entitlements, billing integration (later)
shared         authorization, money/date types, errors, audit events
```

Controllers call application services. A module owns its persistence and invariants. Cross-module reads should use explicit application interfaces or query services rather than reaching into another module's repositories.

### Persistence

- PostgreSQL with Flyway versioned migrations.
- `NUMERIC(19,4)` or an explicitly selected supported scale for amounts; Java `BigDecimal`; never binary floating point.
- Store currency on each account/transaction even while BRL is the only supported currency.
- Store instants in UTC; store the user's IANA timezone (`America/Sao_Paulo` by default) and use local dates for financial dates where appropriate.
- Use foreign keys, unique constraints, and indexes for ownership/household scope and common date/account filters.
- No database-per-service or event sourcing for the MVP. Preserve audit events and source metadata where useful without treating an event log as the primary ledger.

## Core domain model

```mermaid
erDiagram
  USER ||--o{ HOUSEHOLD_MEMBER : joins
  HOUSEHOLD ||--o{ HOUSEHOLD_MEMBER : contains
  HOUSEHOLD ||--o{ ACCOUNT : owns
  ACCOUNT ||--o{ TRANSACTION : records
  CATEGORY ||--o{ TRANSACTION : classifies
  HOUSEHOLD ||--o{ BUDGET : plans
  CATEGORY ||--o{ BUDGET : limits
  ACCOUNT ||--o| CREDIT_CARD : configures
  CREDIT_CARD ||--o{ CARD_INVOICE : groups
  CARD_INVOICE ||--o{ TRANSACTION : contains
```

### Entity notes

- `users`: application identity reference, locale, timezone, lifecycle timestamps. Authentication credentials belong to the identity provider.
- `households`: ownership scope. Every financial record belongs to exactly one household; a personal space is a household with one member.
- `household_members`: `(household_id, user_id, role, status)` with unique active membership. MVP roles: `OWNER`, `MEMBER`.
- `invitations`: household, normalized email, token hash, expiry, inviter, status. Store only a hash of the invitation token.
- `accounts`: household, name, institution label (optional), type, currency, opening balance/date, archived status. A balance view is opening balance plus signed posted ledger movements.
- `transactions`: household, account, type (`INCOME`, `EXPENSE`, `TRANSFER`), amount as positive magnitude, currency, financial date, description, merchant, category, payment method, note, status, created/updated timestamps.
- `transfer_groups`: links exactly two opposite-signed account effects with one shared transfer identity, so internal movement is excluded from income/expense analytics.
- `categories`: household or system scope, name, kind, parent (optional), archived state. Seed Brazilian labels; payment method remains a separate field.
- `budgets`: household, category, period month, amount, currency; unique `(household_id, category_id, period_month)`.
- `credit_cards`: account, credit limit, closing day, due day.
- `card_invoices`: card account, cycle start/end, due date, status. Calculate periods through a single tested domain service; support issuer-specific rules later.
- `audit_events`: actor, household, action, target type/id, timestamp, minimal metadata. Avoid storing full financial payloads in logs.
- Later `bank_connections`, `provider_accounts`, `import_batches`, and external transaction identifiers will be added with provider-scoped idempotency keys.

For transaction edits/deletes, retain normal mutable transaction state for MVP and write security-relevant audit events. A future imported transaction must preserve provider/source identity and reconcile updates idempotently; imported records should not be modeled as fresh inserts on every sync.

## Invariants

1. Every request derives user identity from a verified session/token; clients and AI tools never supply a trusted `user_id`.
2. Every financial query includes an authorized household scope. Household membership is checked server-side for reads and writes.
3. Amounts are positive magnitudes with transaction type defining direction; transfers create balanced opposite effects or an equivalent atomic representation.
4. Currency must match across a transfer in MVP. Cross-currency transfer support is deferred.
5. A transaction can only reference an account/category visible in the same household (system categories are allowed).
6. Balance and report totals are derived from canonical transactions and opening balances; cached aggregates, if added later, must be rebuildable.
7. Deleting a household member revokes access immediately; it does not silently transfer personal records.
8. External provider calls and webhook handling (later) are idempotent and do not block browser requests while syncing.

## API outline

Base path: `/api/v1`. JSON uses ISO-8601 dates and decimal amounts represented as strings to avoid client precision loss. All endpoints require authentication except explicitly public auth/invitation acceptance routes.

| Method and path | Purpose |
|---|---|
| `GET /me` | Current profile and available financial spaces |
| `GET /households` | List spaces the user can access |
| `POST /households` | Create a shared household |
| `POST /households/{id}/invitations` | Invite a member |
| `POST /invitations/{token}/accept` | Accept invitation |
| `GET /accounts` / `POST /accounts` | List/create scoped accounts |
| `GET /accounts/{id}` / `PATCH /accounts/{id}` / `DELETE /accounts/{id}` | Read/update/archive account |
| `GET /transactions` | Filter by account, type, category, and date range; paginated |
| `POST /transactions` | Create income, expense, or transfer |
| `GET /transactions/{id}` / `PATCH /transactions/{id}` / `DELETE /transactions/{id}` | Read/update/delete transaction |
| `GET /categories` / `POST /categories` | List defaults and create household categories |
| `GET /budgets?month=YYYY-MM` / `PUT /budgets/{categoryId}` | Read or upsert monthly budget |
| `GET /dashboard?month=YYYY-MM` | Monthly totals, balances, category spending, recent activity |
| `GET /reports/spending` | Category/account totals for explicit date range |
| `GET /cards/{accountId}/invoices` | Card cycles and invoice totals |
| `POST /privacy/export-requests` | Start export request |
| `POST /privacy/deletion-requests` | Start account deletion workflow |

### API rules

- Accept a household context only as an identifier to validate against membership; never as proof of authorization.
- Use request idempotency keys on writes that may be retried, especially transfer creation.
- Return stable machine-readable error codes and field validation details.
- Use cursor or bounded page pagination for transaction history; set a maximum date range for synchronous reports.
- Do not log amounts, descriptions, tokens, or provider payloads by default.
- Produce an OpenAPI document from the API implementation before frontend integration.

## Security and privacy baseline

- Use a maintained OIDC provider and Spring Security; require MFA for privileged operational access.
- TLS in transit, managed encrypted storage/database backups, private database networking, and a secrets manager in hosted environments.
- Strict household authorization tests at service/API boundaries; rate limits for authentication, exports, and invitation routes.
- Audit access-control changes and privacy actions, with limited retention and no unnecessary transaction details.
- Build data export, account closure, consent/notice presentation, retention rules, and incident handling before public launch.
- Complete LGPD/legal review and provider contractual review before importing real banking data; this document is an engineering plan, not legal advice.

## Future integration boundaries

### Open Finance adapter (later)

Define a provider-neutral interface for consent/connection creation, status, account listing, transaction retrieval, and revocation. Keep provider identifiers and raw payload references separate from normalized accounts/transactions. Add queue-backed sync jobs, webhook signature validation, checkpoints, retry/backoff, idempotency, reconciliation, and visible connection status. Evaluate current provider coverage, contracts, security, and costs before choosing a vendor.

### AI assistant (later)

Expose narrow server-side tools such as `get_expenses(period, category)` and `compare_periods(...)`. The API derives the authorized household from the session. Aggregations are computed deterministically; the model explains structured results and must disclose when data is incomplete. No unrestricted SQL/database access.

## Architecture decisions

### ADR-001: Modular monolith for the first releases

**Status:** Proposed  
**Context:** Early product, unknown scale/team size, finance domain with cross-cutting consistency needs.  
**Decision:** One Spring Boot deployable with domain modules and PostgreSQL.  
**Alternatives:** Microservices from day one; single unstructured CRUD application.  
**Rationale:** A single deployable keeps deployment and transaction boundaries understandable while module ownership prevents domain logic from becoming one undifferentiated layer.  
**Trade-offs:** Independent scaling and deployment are limited; module boundaries must be enforced in code review.  
**Revisit when:** A module needs independent scaling/release cadence or team ownership makes boundaries operationally valuable.

### ADR-002: PostgreSQL relational model

**Status:** Proposed  
**Context:** Financial records have clear relationships, exact amounts, ownership boundaries, and uniqueness/idempotency requirements.  
**Decision:** PostgreSQL with relational constraints and Flyway migrations.  
**Alternatives:** Document database; managed spreadsheet-like persistence.  
**Rationale:** Relational constraints and transactions directly support ledger integrity and household scoping.  
**Trade-offs:** Schema changes require migrations; flexible provider payloads need a separate JSON/raw reference strategy.  
**Revisit when:** Workload or data shape demonstrates a concrete need for another store.

### ADR-003: Personal space represented as a household

**Status:** Proposed  
**Context:** The product should start personal-first while preserving an optional path to shared finances.  
**Decision:** Store every financial record under a household scope; create a one-member personal household for each user.  
**Alternatives:** Add household ownership later; attach every record directly to a user and add a second ownership model later.  
**Rationale:** One authorization and query model covers private and shared spaces without changing the ledger ownership model later.  
**Trade-offs:** Membership and household checks add MVP complexity; UI can still keep personal use simple.  
**Revisit when:** Discovery shows shared use should be postponed enough to justify deferring invitation flows, while retaining a clean ownership boundary.

### ADR-004: Third-party identity and Open Finance providers

**Status:** Proposed  
**Context:** Identity and regulated bank connectivity are high-risk capabilities outside the first manual workflow.  
**Decision:** Use a maintained OIDC identity provider and later integrate Open Finance through a provider adapter, after vendor evaluation.  
**Alternatives:** Build credentials and direct bank integrations in-house; couple domain code to one provider API.  
**Rationale:** Reduces credential handling and provider lock-in while preserving a usable manual-data MVP.  
**Trade-offs:** Vendor cost, availability, and contract dependency; adapter adds a small abstraction cost.  
**Revisit when:** User research, provider coverage, commercial terms, or regulatory structure changes.
