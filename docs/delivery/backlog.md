# Initial delivery backlog

Order is dependency-aware. Each epic should have a demonstrable vertical outcome before expanding scope.

## Phase 0 — Product and engineering setup

- [ ] Validate first audience and interview questions.
- [ ] Confirm solo/team capacity, target launch window, hosting budget, and expected pilot size.
- [ ] Choose repository layout and CI conventions.
- [ ] Define UI design tokens, Portuguese terminology, and responsive navigation.
- [ ] Add PWA manifest, app icons, installability checks, and a service worker limited to static assets.
- [ ] Add offline/error states; keep financial records out of persistent client caches in the MVP.
- [ ] Set up frontend, Spring Boot API, PostgreSQL, Docker Compose, and Flyway baseline.
- [ ] Define API error format, OpenAPI generation, lint/format rules, and secret handling.

## Phase 1 — Manual finance MVP

### Identity and ownership

- [ ] Configure OIDC login, recovery, and local development identity.
- [ ] Create user profile and personal household on first sign-in.
- [ ] Add household-scoped authorization and audit events.
- [ ] Add optional invitation flow with owner/member roles and revocation.

### Ledger

- [ ] Add account model and CRUD/archive endpoints.
- [ ] Seed Brazilian categories and support household categories.
- [ ] Add income/expense CRUD and transaction filters/pagination.
- [ ] Add atomic transfer representation and transfer invariants.
- [ ] Implement account balances from opening balance and transaction movements.
- [ ] Build transactions page and add/edit transaction flow.

### Planning and insights

- [ ] Add monthly category budgets.
- [ ] Implement dashboard queries for month totals, balances, categories, and recent activity.
- [ ] Implement spending reports and CSV export with scope enforcement.
- [ ] Build dashboard, budgets, and reports pages with empty/loading/error states.

### Credit cards and privacy

- [ ] Add card limit and billing cycle configuration.
- [ ] Implement basic invoice period grouping and purchase view.
- [ ] Add data export request flow and deletion workflow design.
- [ ] Document data retention and complete privacy/legal review before production data.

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

Build one complete flow first: sign in → create personal financial space → add one manual account → add an expense → see updated account balance and monthly dashboard total. This validates the key ownership, money, persistence, and UI boundaries before adding secondary modules.
