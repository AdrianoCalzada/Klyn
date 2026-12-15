# Klyn product and engineering spec

Initial planning documents for a Brazilian personal finance SaaS. These documents turn the product direction in the supplied context into an implementation-ready starting point.

## Working decisions

- Market: Brazil; interface language: Brazilian Portuguese; first currency: BRL.
- Product: personal finance by default, with optional shared households designed into ownership boundaries.
- Delivery: installable Progressive Web App (PWA); freemium SaaS direction.
- MVP: manual account and transaction management, dashboard, categories, budgets, reports, and basic credit card tracking. Open Finance and transaction automation follow after validating the manual workflow.
- Architecture: modular monolith with a React/TypeScript frontend, Java/Spring Boot API, PostgreSQL, and Flyway.
- Open Finance: integrate through a provider adapter; provider selection remains an evaluation task.

## Documents

- [Product design](../design.md)
- [Domain context](../CONTEXT.md)
- [Product requirements](product/PRD.md)
- [Architecture, domain model, and API outline](architecture/overview.md)
- [Delivery backlog](delivery/backlog.md)

## Assumptions to validate

The source context does not specify team size, target scale, delivery date, or cloud/provider budget. This plan assumes an early-stage product built by a small team, prioritizes a single deployable backend, and avoids infrastructure choices that require an operations team. Revisit those assumptions before production deployment.
