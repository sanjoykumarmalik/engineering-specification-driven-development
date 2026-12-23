# HAND-4 · Withdraw an outstanding offer

The current owner can withdraw a pending handover before acceptance. Both commands use the same expected revision. Only the named recipient can accept. An old revision yields STALE before any actor decision. A refusal leaves the entire business state unchanged. A successful withdrawal clears the target, retains the owner and increments the revision exactly once.

| Clause | Positive observation | Negative observation |
| :--- | :--- | :--- |
| AC1 · Owner can withdraw | C01 | C02 |
| AC2 · Recipient can accept only a current offer | C03 | C04 |
| AC3 · A completed transfer closes the prior offer | C05 | C08 |

The instructor's starting state is M/R/4. Identity, site and active-case eligibility are trusted prerequisites. Operation replay and real concurrent storage are separate work.
