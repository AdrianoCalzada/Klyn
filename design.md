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

The exact fidelity to the Rocket Money reference remains an open product decision; the current recommendation is a Klyn-branded adaptation rather than a pixel-close copy.

## MVP boundary

The MVP includes manual account and transaction management, a dashboard, categories, budgets, reports, and basic credit-card tracking. Open Finance and transaction automation follow after the manual workflow is validated.

## Proposed first vertical slice

Pending product confirmation, the first increment is a thin end-to-end monthly cash-flow slice:

- Open the responsive PWA and view seeded BRL transactions.
- Group transactions by category.
- Show current-month income, expenses, and monthly net balance.
- Cover mobile and desktop layouts plus loading, empty, and error states.

This slice intentionally defers bank integrations, recurring rules, authentication hardening, budgets, and notifications.

## Delivery direction

- React and TypeScript frontend.
- Java and Spring Boot API.
- PostgreSQL with Flyway migrations.
- Dockerized local and deployment workflows.
- Modular monolith until product usage proves that a different boundary is needed.

## Product decisions still open

1. Confirm the first valuable increment: the proposed monthly cash-flow slice or a dashboard shell with demo data only.
2. Confirm reference fidelity: Klyn-branded adaptation or pixel-close visual replication.

