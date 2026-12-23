| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | lint/1/read/10 | lint | One extension |
| C02 | report/1/report/20 lint/1/read/10 | lint>report | Explicit rank |
| C03 | a/1/read/1 b/1/report/1 | ORDER_COLLISION | Ambiguous priority |
| C04 | b/1/report/1 a/1/read/1 | ORDER_COLLISION | Order independent rejection |
| C05 | a/1/read/1 a/1/read/2 | NAME_COLLISION | One binding per name |
| C06 | a/2/read/1 | INCOMPATIBLE | Unsupported major |
| C07 | a/1/write/1 | DENIED | No write grant |
| C08 | a/1/read/1 b/2/report/2 | INCOMPATIBLE | Reject whole candidate |
