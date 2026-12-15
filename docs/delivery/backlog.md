# Initial delivery backlog

Order is dependency-aware. Each epic should have a demonstrable vertical outcome before expanding scope.

## Phase 0 — Product and engineering setup

- [ ] Validate first audience and interview questions.
- [ ] Confirm solo/team capacity, target launch window, hosting budget, and expected pilot size.
- [x] Choose repository layout and CI conventions.
- [x] Define UI design tokens, Portuguese terminology, and responsive navigation.
- [x] Add PWA manifest, app icons, installability checks, and a service worker limited to static assets.
- [x] Add offline/error states; keep financial records out of persistent client caches in the MVP.
- [x] Set up frontend, Spring Boot API, PostgreSQL, Docker Compose, and Flyway baseline.
- [x] Define API error format, OpenAPI generation, lint/format rules, and secret handling.

## Phase 1 — Manual finance MVP

### Identity and ownership

- [ ] Configure OIDC login, recovery, and local development identity.
- [x] Create user profile and personal household on first sign-in.
- [ ] Add household-scoped authorization and audit events.
- [ ] Add optional invitation flow with owner/member roles and revocation.

### Ledger

- [x] Add account model and create/list endpoints (edit/archive deferred).
- [x] Seed Brazilian categories (household categories deferred).
- [ ] Add income/expense CRUD and transaction filters/pagination.
- [ ] Add atomic transfer representation and transfer invariants.
- [ ] Implement account balances from opening balance and transaction movements.
- [ ] Build transactions page and add/edit transaction flow.

### Planning and insights

- [ ] Add monthly category budgets.
- [x] Implement dashboard queries for month totals, net balance, categories, and recent activity.
- [ ] Implement spending reports and CSV export with scope enforcement.
- [x] Build dashboard, accounts, and add-expense pages with empty/loading/error states (budgets/reports deferred).

### Credit cards and privacy

- [ ] Add card limit and billing cycle configuration.
- [ ] Implement basic invoice period grouping and purchase view.
- [ ] Add data export request flow and deletion workflow design.
- [ ] Document data retention and complete privacy/legal review before production data.

## Current sprint — Trusted manual ledger

The first slice proved the end-to-end path. The next sprint makes that path trustworthy after the first write by expanding the ledger while keeping every headline number derived and traceable. The detailed plan, self-grill decisions, task split, and acceptance evidence live in [Sprint 02 — Trusted manual ledger](sprint-02-trusted-ledger.md).

Priority order:

1. Transaction list plus income/expense create, edit, and delete.
2. Ledger-derived running account balances and dashboard reconciliation.
3. Household authorization, decimal/date validation, idempotent writes, and responsive failure states.
4. Filters and pagination needed to find a record without adding unrelated modules.

Deferred for this sprint: transfers, card semantics, budgets, reports, exports, invitations, real OIDC provider wiring, and Open Finance.

## Phase 2 — Banking automation

- [ ] Compare current Brazilian Open Finance provider coverage, contracts, security posture, and pricing.
- [ ] Define provider-neutral connection/account/transaction contracts.
- [ ] Add consent and connection lifecycle UI.
- [ ] Add background synchronization jobs, retry/backoff, webhooks, and checkpoints.
- [ ] Add external IDs, idempotent imports, pending/posted reconciliation, and duplicate handling.
- [ ] Show last sync, connection health, and user-visible import corrections.
- [ ] Add categorization suggestions with user confirmation and feedback.

## Phase 3 — Recurring commitments and optimization

- [ ] Detect recurring transaction candidates and let users confirm/ignore them.
- [ ] Add subscriptions, bills, reminders, and future card commitments.
- [ ] Add savings goals and net worth from supported asset/debt records.
- [ ] Add richer comparisons and financial insights with source transaction drill-down.

## Phase 4 — SaaS operations and AI

- [ ] Define free/premium entitlements and pricing from validation.
- [ ] Integrate payment provider and subscription lifecycle.
- [ ] Add operational monitoring, error reporting, backups, and recovery procedure.
- [ ] Add privacy-safe product analytics and user notifications.
- [ ] Add AI tools over authorized deterministic analytics; disclose data coverage and uncertainty.
- [ ] Complete security review and production-readiness review.

## First vertical slice

Build one complete flow first: sign in → create personal financial space → add one manual account → add an expense → see updated monthly dashboard totals. This validates the key ownership, money, persistence, and UI boundaries before adding secondary modules.

### Delivered

- Session-based local dev identity with server-side household resolution.
- One BRL manual account create/list flow, seeded categories, and expense create flow.
- Explicit `YYYY-MM` dashboard with income, expense, monthly net balance, category breakdown, and transaction trace.
- Household-scoped API integration tests, Vitest unit tests, Playwright e2e at 360/768/1440, CI workflow, Docker Compose runtime, and committed OpenAPI.

### Deferred

Real OIDC, audit events, invitations, account edit/archive, transaction edit/delete/filter pagination, account running balance, transfers, budgets, cards, reports, exports, notifications, imports, and Open Finance.
