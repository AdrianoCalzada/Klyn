# Sprint 02 specification — Trusted manual ledger

**Status:** Ready for implementation
**Product goal:** Make the first manual-finance slice trustworthy after the first write.
**Source sprint plan:** [Sprint 02 — Trusted manual ledger](../delivery/sprint-02-trusted-ledger.md)

## Problem

The first slice proves sign-in, personal-space creation, account creation, one expense, and a monthly dashboard. A person still cannot correct a mistake, record income, inspect the full ledger, or verify an account's running balance. Sprint 02 closes that trust gap without introducing unrelated finance modules.

## User outcome

Given an authenticated personal-space member and at least one manual BRL account, the person can:

1. Record an income or expense.
2. Find records by month, account, and type.
3. Edit or delete a record.
4. See the account running balance and monthly dashboard totals update immediately.
5. Trace every displayed total to the transactions that compose it.

## Scope

### Included

- Manual income and expense CRUD.
- Transaction list with month, account, and type filters.
- Ledger-derived running account balance.
- Reconciled dashboard monthly net and category totals.
- Exact BRL validation and pt-BR display.
- Household authorization on every read and write.
- Idempotent create behavior for retries and double submission.
- Responsive mobile/tablet/desktop states at 360, 768, and 1440 pixels.

### Excluded

- Transfers.
- Credit-card purchase, invoice, available-credit, or statement semantics.
- Budgets, reports, CSV export, notifications, or Open Finance.
- Household invitations and shared permissions beyond the existing personal-space member.
- Account edit/archive behavior.
- Real OIDC provider wiring; the local development identity remains behind its explicit seam until provider configuration is selected.

## Domain rules

1. **Account balance:** `opening_balance + income - expense` for transactions dated on or after the account opening date.
2. **Monthly net:** income minus expenses whose financial date belongs to the selected `YYYY-MM` in `America/Sao_Paulo`.
3. **Money:** BRL amount is positive, has at most two decimal places, persists as an exact decimal, and crosses the API as a JSON string. The UI accepts Brazilian separators and displays `R$` with two decimals.
4. **Financial date:** a date selected by the person, not a client timestamp. The server applies month filtering; the client does not infer the server's current month.
5. **Category:** missing category renders as `Sem categoria`, is included in expense totals, and remains traceable to its transaction.
6. **Ownership:** the server derives the household from the authenticated session. Client-supplied user or household identifiers cannot widen access.
7. **Mutation truth:** edit and delete recompute affected totals from the ledger. No endpoint may rely on a client-provided previous balance or summary.
8. **Idempotency:** a retried create with the same idempotency key and equivalent payload returns the original result; reusing the key with a different payload is rejected.
9. **Stale mutations:** an update or delete against a stale version is rejected without changing the current record. The UI reloads the current record and explains the conflict.

## API contract

The contract is owned by S02-01 and must be reflected in `docs/api/openapi.json` before implementation begins.

### Transaction read

`GET /api/transactions?month=YYYY-MM&accountId=<id>&type=INCOME|EXPENSE&page=0&size=50`

- `month` is optional for the all-records view but, when present, is an explicit calendar month.
- Response includes `items`, `page`, `size`, `totalItems`, and `totalPages`.
- Each item includes `id`, `accountId`, `accountName`, `type`, `amount`, `financialDate`, `description`, `categoryId`, and `categoryName`.
- `amount` is a decimal string; dates are `YYYY-MM-DD` in transport and `dd/mm/yyyy` in the UI.
- Results are ordered by financial date descending, then stable creation/id order.

### Transaction create

`POST /api/transactions`

Headers:

- `Idempotency-Key: <client-generated key>`

Body:

```json
{
  "accountId": "account-id",
  "type": "EXPENSE",
  "amount": "1234.56",
  "financialDate": "2026-12-10",
  "description": "Aluguel",
  "categoryId": "housing"
}
```

- `type`, `amount`, `financialDate`, `accountId`, and `description` are required for both types.
- `categoryId` is optional; absence is returned and displayed as `Sem categoria`.
- Invalid input returns the existing structured API error with field-level details and persists nothing.
- A successful response returns the created transaction plus refreshed account/dashboard-relevant identifiers or a cache-busting version.

### Transaction update and delete

- `PATCH /api/transactions/{id}` accepts the editable fields and an `expectedVersion`.
- `DELETE /api/transactions/{id}` accepts an `expectedVersion` and returns `204` on success.
- Both enforce household scope, account opening-date rules, exact money rules, and stale-version rejection.
- Delete is explicit in the UI and never represented as a silent list disappearance.

### Account balance

`GET /api/accounts/{id}/balance`

Response:

```json
{
  "accountId": "account-id",
  "openingBalance": "5000.00",
  "income": "2500.00",
  "expenses": "1234.56",
  "balance": "6265.44"
}
```

All values are derived from the account opening balance and authorized transaction rows.

## UI specification

### Transactions page

- Page title is `Lançamentos`.
- Filters are labeled in pt-BR: `Mês`, `Conta`, and `Tipo`.
- Type values are `Receitas`, `Despesas`, and `Todos`.
- Each row exposes date, description, category, account, signed amount, and an accessible edit action.
- Empty state names the active filter and offers `Adicionar lançamento`.
- Delete requires a confirmation with the record description and formatted amount.
- In-flight submit disables the action and preserves form input; retry after a network failure is explicit.

### Income/expense form

- Reuse the existing expense form patterns for income.
- Amount input uses a numeric keyboard on mobile and accepts `1.234,56` and `1234.56`.
- Validation is shown next to the field in pt-BR; no raw server or English error leaks into the UI.
- Category selection includes `Sem categoria` as an intentional option.
- Successful save returns to the list and visibly updates the row and totals without a full-page reload.

### Reconciliation

- Account detail shows `Saldo atual` and identifies it as the account running balance.
- Dashboard continues to show `Saldo do mês` and identifies it as monthly net.
- Every summary card and category total links to or filters the transaction list to its composing records.
- Income/expense/balance differences are not communicated by color alone.

## Acceptance matrix

| Area | Pass condition | Evidence |
| --- | --- | --- |
| Create income | One valid income appears once and increases account balance/month income | API test + Playwright |
| Create expense | One valid expense appears once and decreases balance/month net | API test + Playwright |
| Duplicate submit | Same idempotency key creates exactly one record | API integration test |
| Edit | Changing amount/type/date/category updates every affected total | API integration test + UI test |
| Delete | Removing a record restores prior derived totals | API integration test + Playwright |
| Opening date | Pre-opening transaction is rejected with no persistence | API integration test |
| Month boundary | Sao Paulo financial date stays in the selected local month | API test |
| Precision | `0,10 + 0,20` and large BRL values reconcile without float drift | API and format tests |
| Authorization | A member cannot read or mutate another household's record | API integration test |
| Race safety | A slow previous-month response cannot repaint the current month | Frontend test |
| Responsive | No horizontal scroll or clipped totals at 360/768/1440 | Screenshots + browser run |
| Privacy baseline | Service worker caches static assets only; no financial payloads/logs | Cache and console check |
| Accessibility | Labels, keyboard focus, touch targets, contrast, and non-color cues pass | Accessibility checklist |

## Ticket order

1. **S02-01 — Define trusted ledger contract and invariants.** Blocks all implementation; freezes the API and domain rules.
2. **S02-02 — Build backend manual ledger CRUD and derived balances.** Depends on S02-01; provides the reliable source of truth.
3. **S02-03 — Build responsive transaction ledger experience.** Depends on S02-01 and the usable API path from S02-02.
4. **S02-04 — Verify trusted ledger end to end.** Runs against the integrated result and owns the acceptance matrix.

## Public tickets

- [S02-01 — Contract and invariants](https://github.com/AdrianoCalzada/Klyn/issues/2)
- [S02-02 — Backend CRUD and derived balances](https://github.com/AdrianoCalzada/Klyn/issues/3)
- [S02-03 — Responsive transaction experience](https://github.com/AdrianoCalzada/Klyn/issues/4)
- [S02-04 — End-to-end verification](https://github.com/AdrianoCalzada/Klyn/issues/5)

## Ready checklist

- [ ] S02-01 contract examples and error cases reviewed.
- [ ] S02-02 migration/query plan names the exact source tables and invariants.
- [ ] S02-03 page states and form copy use the existing Klyn design language.
- [ ] S02-04 test data fixes a deterministic Sao Paulo month and includes large, zero, invalid, uncategorized, and boundary values.
- [ ] No ticket expands into transfers, cards, budgets, reports, sharing, or provider selection.
