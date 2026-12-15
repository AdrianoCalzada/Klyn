# Klyn domain context

This glossary records the product language used to describe Klyn. It intentionally avoids implementation details.

## Terms

- **Person**: An individual who uses Klyn to understand and manage personal finances.
- **Household**: An optional group of people who share selected financial information and responsibilities.
- **Personal space**: A household with one person, used by default for private finances.
- **Account**: A financial container tracked by a person or household, such as a bank account, wallet, or credit card.
- **Transaction**: A dated movement of money associated with an account and category.
- **Category**: A meaningful classification used to organize transactions and understand spending.
- **Income**: Money entering the selected financial view during a period.
- **Expense**: Money leaving the selected financial view during a period.
- **Monthly cash flow**: The income, expenses, and resulting net balance for a calendar month.
- **Monthly net balance**: Income minus expenses for the selected calendar month; this is distinct from an account's running balance.
- **Running account balance**: An account's opening balance plus its recorded income minus its recorded expenses, using transactions on or after the account opening date.
- **Ledger-derived total**: A balance or summary calculated from the opening balance and transaction records at read time; it is not an independently mutable counter.
- **Sem categoria**: The display label for a transaction without a category; it is included in totals and remains traceable to its transaction.

## Open language

- Household membership, sharing permissions, and ownership boundaries need product decisions before shared workflows are built. The first slice treats a personal space as a one-member household.
- Account running balance is now defined for manual non-card accounts; available credit and statement balance remain separate concepts for future credit-card workflows.
- Account archive behavior is deferred until the ledger supports editing and deletion; archived-account visibility and transaction rules are not implied by the current balance definition.
