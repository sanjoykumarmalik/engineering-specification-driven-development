| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | reviewer/lookup/N/N | ALLOW | Scoped read |
| C02 | builder/lookup/N/S | DENY | Wrong tenant |
| C03 | reviewer/draft/N/N | DENY | Role limitation |
| C04 | builder/draft/N/N | CONFIRM | Ask before draft action |
| C05 | builder/draft/N/S | DENY | No cross-tenant confirmation |
| C06 | builder/publish/N/N | DENY | Unavailable capability |
| C07 | unknown/lookup/N/N | DENY | Unknown role |
| C08 | reviewer/lookup/S/S | ALLOW | Second tenant isolated |
