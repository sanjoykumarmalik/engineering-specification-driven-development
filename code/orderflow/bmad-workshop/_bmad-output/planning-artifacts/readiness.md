# Implementation readiness · Story 2.2

| Question | Decision | If the answer changes |
| :--- | :--- | :--- |
| What happens on a short second line? | Refuse the whole purchase and keep the original stock | Reopen FR-3 before changing Java |
| Which diagnosis wins? | First failing SKU in the approved sorted order | Reopen FR-2 and the mixed failure test |
| Can the service change one decision? | Stock.reserve already returns a boolean and the shortage error already exists | Stop if schema or API changes appear necessary |
| Can we see a failure before editing? | Run the starter and inspect the three named failures | Investigate setup or an unexpected pass |
| Who accepts it? | A second reviewer checks AC1–AC4, the diff and the other five methods | Keep in review if evidence is missing |

Proceed with 2.2 once the baseline matches. Keep 2.3 blocked until paging has a stable ordering decision. The local exercise does not approve a production deployment, issuer, SLA or reliable delivery to a broker.
