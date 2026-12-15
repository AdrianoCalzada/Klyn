# Product requirements: Klyn

**Status:** Draft for product validation  
**Market:** Brazil  
**Platform:** Progressive Web App (PWA), responsive and installable on supported browsers  
**Product model:** Freemium SaaS (pricing and limits to validate)

## Product direction

Klyn helps people in Brazil understand, organize, and improve their finances in one place. It should make monthly cash flow and upcoming commitments easy to understand, while reducing the effort required to keep financial records current.

### Initial audience

Brazilian professionals who use multiple accounts or cards and want a clearer view of spending. The initial experience should work for one person. A user may later invite a partner or family member into an optional shared household.

### Product principles

1. Show where every amount came from and which period it covers.
2. Make routine tracking quick; never require a bank connection to get value.
3. Treat PIX as a payment method/transaction attribute; categorize the purchase by what it was for.
4. Make shared access explicit and scoped to a household.
5. Give users control over financial data, imports, and connected institutions.

## MVP outcomes

- A user can create an account and establish a personal financial space.
- A user can record manual accounts, income, expenses, and transfers.
- A user can answer: how much came in, how much went out, where it went, and how much remains this month.
- A user can set category budgets and see progress for a selected month.
- A user can record card purchases and track a basic monthly invoice/commitment view.
- A household owner can invite another user with explicit membership and role boundaries; shared finances are optional.

## MVP scope

### Included

- Sign up, sign in, account recovery, and onboarding.
- Personal financial space; optional household and member invitation foundations.
- Manual cash, checking, savings, and credit card accounts with opening/current balance handling.
- Transactions: create, view, edit, delete, search/filter, notes, date, merchant/description, amount, category, account, and payment method.
- Income, expense, and transfer transaction types. Transfers are excluded from income/expense totals.
- Default Brazilian category set, with user-created categories.
- Dashboard for a selected month: income, expenses, net cash flow, account balances, category spending, recent transactions, and budget status.
- Monthly category budgets and progress indicators.
- Basic card setup: limit, closing day, due day, purchases, and invoice period. MVP does not attempt to reproduce every issuer's installment or fee calculation.
- Simple reports by month, category, and account; CSV export of a user's own records.
- Responsive desktop and mobile web layouts in Brazilian Portuguese, BRL formatting, and America/Sao_Paulo date display.
- PWA manifest, app icons, installability, and a service worker for the application shell. Financial screens remain online-first; sensitive financial data is not cached for offline use in the MVP.
- Data export and account deletion workflow designed into the product.

### Excluded from first release

- Open Finance connections, automatic imports, and synchronization.
- Automatic categorization, recurring-payment detection, and subscription cancellation.
- Payment initiation, custody of funds, or moving money.
- Investment valuation, credit scoring, tax filing, and financial advice.
- AI assistant and predictive financial projections.
- Native mobile applications and multi-currency support.
- Offline financial-data viewing or editing.
- Advanced card installment schedules and provider-specific invoice reconciliation.

## Follow-on releases

1. **Banking automation:** select an Open Finance provider, consent/connection flows, account and transaction sync, idempotent imports, connection health, and user-reviewed categorization.
2. **Optimization:** recurring transaction and subscription candidates, bills/reminders, goals, net worth, and richer analytics.
3. **Commercialization:** plan entitlements, payment provider, notifications, product analytics, operational monitoring, and production readiness.
4. **Financial assistant:** controlled tools over authorized, aggregated data; calculations remain deterministic and explainable.

## Key user journeys

### First-run setup

1. Create an account and accept the privacy notice.
2. Create a personal space (or accept an invitation to a household).
3. Add a first account and opening balance, or start with an empty account.
4. Add/import no data by default; explain the manual workflow and optional future connections.
5. Land on the current month's dashboard with a clear empty state and one action to add a transaction.

### Record a transaction

1. Choose income, expense, or transfer.
2. Enter amount, date, description, account, category, and optional payment method/note.
3. Save and update account balance, dashboard totals, and budget progress consistently.
4. Allow edits and deletion with totals recalculated from the transaction ledger.

### Review the month

1. Select a month.
2. Compare income, expenses, and net cash flow.
3. Inspect category totals, budget status, and transactions behind each aggregate.
4. Export the visible records if needed.

### Share a household

1. Owner creates a household and invites a member.
2. Invitee accepts and sees only records owned by that household.
3. Membership can be revoked; personal data remains personal and is never silently merged into the household.

## Functional requirements and acceptance criteria

| ID | Requirement | Acceptance criteria |
|---|---|---|
| FR-1 | Secure identity and financial-space access | Authenticated requests resolve a server-side user; every record read/write is scoped to a personal space or authorized household. |
| FR-2 | Manual accounts | User can add, edit, archive, and view accounts; balances use exact decimal arithmetic and show currency. |
| FR-3 | Transactions | User can create, edit, and delete income, expense, and transfer records; invalid amount/date/account combinations are rejected. |
| FR-4 | Transfers | A transfer has linked debit/credit legs or an equivalent explicit representation and does not inflate income or expense totals. |
| FR-5 | Categories | System supplies editable/useable Brazilian defaults; each transaction has at most one primary category in MVP. |
| FR-6 | Dashboard | All headline figures can be traced to transactions/accounts for the selected month; transfers are excluded from income/expense totals. |
| FR-7 | Budgets | User can define one monthly budget per category and see spent/remaining/over-budget amounts for the selected month. |
| FR-8 | Basic cards | User can set a card limit and cycle days, record purchases, and view purchases grouped into a simple invoice period. |
| FR-9 | Reports/export | Filters use an explicit date range and exports include only records the requesting user may access. |
| FR-10 | Shared household | Invitation, membership role, and revocation are explicit; access checks apply to every endpoint. |
| FR-11 | Privacy controls | User can request an export and account deletion; deletion behavior and legally required retention are documented before launch. |

## Product metrics

Instrument these after defining consent and data-retention rules:

- Activation: new users who add an account and at least three transactions in their first session/week.
- Habit: users who return and review or update finances in a later week.
- Value: users who view a budget/report and act on a category or transaction.
- Data quality: edited categories, duplicate corrections, and balance discrepancy reports.
- Commercial: free-to-paid conversion and paid retention after plans are defined.

Do not use raw financial amounts or descriptions as general product analytics properties.

## Decisions still to validate

- Whether shared household support belongs in the first release or should be limited to an ownership model and shipped later.
- Free-tier limits and premium features.
- Which user research segment to prioritize first.
- Required identity provider and account-recovery approach.
- Brazilian privacy/legal review, retention schedule, and processor agreements before handling real customer financial data.
