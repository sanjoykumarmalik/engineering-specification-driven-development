| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | v1 read/a/a edit/b/b repeat/b/b restore/a/a | COMPATIBLE | All assertions hold |
| C02 | v1 read/a/a edit/b/b repeat/b/b restore/a/b | DRIFT restore | Rollback lost |
| C03 | v1 read/a/a edit/b/b repeat/b/b | UNKNOWN restore | Rollback untested |
| C04 | v1 read/a/a edit/b/c repeat/b/d restore/a/a | DRIFT edit,repeat | Two different outcomes |
| C05 | v1 read/a/a edit/b/- repeat/b/b restore/a/a | UNKNOWN edit | No observation |
| C06 | v2 read/a/a | FORMAT | New result schema |
| C07 | v1 read/a/a edit/b/b restore/a/a | UNKNOWN repeat | No second pass |
| C08 | v1 read/a/c | DRIFT read | Known discrepancy takes priority |
