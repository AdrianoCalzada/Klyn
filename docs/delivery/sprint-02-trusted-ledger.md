# Sprint 02 — Trusted manual ledger

Implementation specification: [Sprint 02 specification — Trusted manual ledger](../specs/sprint-02-trusted-manual-ledger.md). Public execution tickets are linked there.

## Sprint goal

After recording a first movement, a person can inspect and correct their manual ledger and trust that account balances and monthly dashboard numbers reconcile to the underlying records.

## Product outcome

Klyn moves from a successful one-entry demo to a usable manual ledger. The person can see all relevant records, add income or expenses, correct mistakes, remove a record, and trace every headline amount back to transactions. The experience stays mobile-first, desktop-usable, pt-BR, and BRL-native.

## Self-grill decisions

These decisions close the questions that could otherwise cause implementation churn:

1. **What is the valuable outcome?** Correctness after the first write. We prioritize inspection, correction, and reconciliation over new modules.
2. **What is the source of truth?** The account opening balance and transaction records. Balances and summaries are derived, never independently incremented.
3. **What does balance mean?** Account running balance is opening balance plus recorded income minus recorded expenses on or after the account opening date. Dashboard balance remains monthly net: income minus expenses in the selected month.
4. **What is the time rule?** Financial dates are calendar dates interpreted in `America/Sao_Paulo`. Month filters use an explicit `YYYY-MM`; the client does not calculate the server's current month.
5. **What is the money rule?** BRL inputs accept positive values with at most two decimal places, persist as exact decimal values, travel as JSON decimal strings, and display with pt-BR formatting. Floating-point arithmetic is not permitted in totals.
6. **What is the category rule?** Missing categories display as `Sem categoria`, remain included in totals, and remain traceable to their transaction.
7. **What is deliberately not solved?** Transfers, card purchase/invoice timing, budgets, reports, sharing invitations, account archive semantics, and real OIDC provider wiring remain outside this sprint.

## In-scope stories

### S1 — Inspect accounts and running balances

As a person, I can see each manual account and its current running balance so I understand the effect of all recorded movements.

Acceptance:

- The balance equals opening balance plus all valid income minus all valid expenses dated on or after the opening date.
- A transaction before the opening date is rejected with a field-level error and does not change any total.
- Account and dashboard totals use the same decimal-safe ledger rules.
- No card available-credit or statement-balance language appears in this flow.

### S2 — Record income and expenses

As a person, I can record an income or expense with account, amount, financial date, description, and optional category so the ledger represents both sides of my cash flow.

Acceptance:

- Amount must be greater than zero and have no more than two decimal places; Brazilian separators are accepted and normalized.
- The account, transaction type, and financial date are required; an absent category displays as `Sem categoria`.
- A successful write updates the transaction list, account balance, and selected-month dashboard without a manual refresh.
- The authenticated household is derived server-side; no client-supplied owner or household is trusted.
- Retrying the same submission or double-tapping creates one record, not duplicates.

### S3 — Correct and remove records

As a person, I can edit or delete a transaction so a data-entry mistake does not permanently distort my finances.

Acceptance:

- Editing amount, type, account, category, description, or financial date recomputes all affected balances and summaries from the ledger.
- Deleting a transaction removes it from lists and restores every affected total exactly.
- A stale or unauthorized edit/delete is rejected without changing another household's data.
- The UI makes the destructive delete action explicit and confirms the resulting state.

### S4 — Find and trace records

As a person, I can filter the transaction list by month, account, and type, and trace dashboard totals to the records that compose them.

Acceptance:

- Month changes never display a previous month's figures under the new label, including during rapid navigation.
- Category totals reconcile with the expense total; every displayed amount has a corresponding transaction view.
- Empty, loading, error, and offline states are distinct and do not present stale financial data as current.
- The list remains usable at 360, 768, and 1440 pixels with deliberate wrapping or truncation for long descriptions and large BRL amounts.

## Ordered implementation tasks

1. **Contract first:** extend the OpenAPI contract for transaction list/create/update/delete, account balance, validation errors, filters, and idempotency behavior.
2. **Backend ledger:** add exact validation, household-scoped CRUD, opening-date invariants, derived balance queries, and deterministic month/account/type filters.
3. **Frontend ledger:** add the transactions route, reusable income/expense form, edit/delete flow, account balance display, filters, and responsive states in Klyn's existing visual language.
4. **Integration hardening:** make writes idempotent, reject stale mutations safely, preserve server-derived household scope, and keep financial responses out of the service-worker cache.
5. **Evidence:** exercise the acceptance matrix and capture mobile/tablet/desktop screenshots plus API, unit, and Playwright evidence.

## Delivery split

- **Backend:** transaction CRUD and queries, balance derivation, validation, idempotency, authorization, migrations, and API tests.
- **Frontend:** transaction list/form, account balance, edit/delete confirmation, filters, states, formatting, and responsive tests.
- **Platform/integration:** OpenAPI and Compose compatibility, migration startup, cache policy, and end-to-end smoke path.
- **Quality:** precision, month-boundary, opening-date, authorization-isolation, duplicate-submit, stale-response, accessibility, and 360/768/1440 checks.

## Definition of done

- The four stories pass their acceptance criteria in a clean Docker Compose run.
- API tests cover decimal validation, exact reconciliation, household isolation, opening-date boundaries, idempotent retry, and edit/delete recomputation.
- Frontend tests cover pt-BR/BRL formatting, form/list states, filters, and race-safe month navigation.
- Playwright covers sign-in → account → income/expense → edit/delete → dashboard/account reconciliation at 360, 768, and 1440 pixels.
- OpenAPI, glossary, backlog status, and evidence are updated with the implementation.
- Browser console is clean; no authenticated API response or financial data is cached or logged.

## Release gate and explicit deferrals

This sprint is suitable for internal validation with the existing local development identity. Real OIDC provider wiring is a release gate before external pilot use, not a reason to dilute the ledger outcome here. Transfers, card invoice semantics, budgets, reports, sharing, and Open Finance remain separate backlog decisions.
