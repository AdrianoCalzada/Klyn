# Derive balances from the ledger

Klyn will calculate account running balances and dashboard totals from the account opening balance plus transaction records instead of maintaining mutable counters. This favors auditability, exact edit/delete behavior, and traceable summaries over premature read optimization; a later materialized projection can be introduced only after measured scale requires it.
