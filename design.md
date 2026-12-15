# Klyn design

## Product direction

Klyn is a Brazilian personal-finance SaaS for people who want a clear view of their money in Brazilian Portuguese and BRL. It is personal by default, with optional shared-household boundaries designed into the product model.

The product starts with a manual workflow so the team can validate the core experience before adding Open Finance integrations or transaction automation.

## Product experience

- Mobile-first progressive web app that remains comfortable on desktop screens.
- Clear monthly cash-flow overview before deeper detail.
- pt-BR language and BRL formatting throughout the experience.
- Klyn-owned visual language and content, using the Rocket Money reference for information architecture and interaction inspiration.
- Explicit loading, empty, error, and success states for every primary workflow.

The confirmed direction is a Klyn-branded adaptation of the reference structure and interactions, not a pixel-close visual copy.

## MVP boundary

The MVP includes manual account and transaction management, a dashboard, categories, budgets, reports, and basic credit-card tracking. Open Finance and transaction automation follow after the manual workflow is validated.

## First vertical slice

The first increment is a thin end-to-end manual-finance slice:

- An authenticated person opens the responsive PWA and reaches their personal space.
- The person creates one manual BRL account.
- The person records one expense with a date, description, account, and category.
- The monthly dashboard shows income, expenses, and monthly net balance, with amounts traceable to transactions.
- Fixed deterministic fixture dates support explicit month selection and repeatable tests.
- Transfers are out of scope; uncategorized transactions display as `Sem categoria`.
- Mobile and desktop layouts include loading, empty, error, and offline states.

This slice intentionally defers bank integrations, recurring rules, authentication hardening, credit-card statement semantics, budgets, and notifications.

## Delivery direction

- React and TypeScript frontend.
- Java and Spring Boot API.
- PostgreSQL with Flyway migrations.
- Dockerized local and deployment workflows.
- Modular monolith until product usage proves that a different boundary is needed.

## Next sprint direction

Sprint 02 is **Trusted manual ledger**. The outcome is that a person can inspect and correct the records created in the first slice without losing trust in the numbers:

- Add income and expense records, then edit or delete them from a transaction view.
- Show each manual account's running balance from its opening balance and recorded movements.
- Recompute dashboard monthly net and category totals from the ledger, with drill-down to the composing transactions.
- Preserve decimal-string money, `America/Sao_Paulo` financial dates, household authorization, and responsive pt-BR/BRL states.

The sprint explicitly defers transfers, card statement semantics, budgets, reports, sharing invitations, and real OIDC provider wiring. See [Sprint 02 — Trusted manual ledger](docs/delivery/sprint-02-trusted-ledger.md) for the ordered backlog and acceptance evidence.

## Confirmed product decisions

1. The first increment is a real manual account and expense flow, not a seeded dashboard-only demo.
2. Rocket Money is a structural and interaction reference; Klyn owns the visual language.
3. Dashboard balance means monthly net: income minus expenses.
4. Seed and fixture dates are fixed and deterministic, with explicit month selection.
5. The first slice excludes transfers and renders uncategorized items as `Sem categoria`.
