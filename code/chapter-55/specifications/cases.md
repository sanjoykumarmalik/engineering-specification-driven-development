| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | blocked,ready,reject blocked,ready,reject blocked,ready,reject | REVIEW | Round trip |
| C02 | blocked,ready,reject ready,blocked,reject blocked,ready,reject | DRIFT | Order changed |
| C03 | blocked,ready,reject blocked,ready,reject - | RESTORE | Lost fallback |
| C04 | - - - | BASELINE | No experiments |
| C05 | blocked,ready,reject blocked,ready blocked,ready,reject | DRIFT | Missing negative |
| C06 | blocked,ready,reject - - | RESTORE | Both paths broken |
| C07 | ready ready ready | BASELINE | Consistent defect |
| C08 | blocked,ready,reject blocked,ready,reject,reject blocked,ready,reject | DRIFT | Repeated event |
