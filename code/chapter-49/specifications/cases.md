| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | b T1/done/b/pass | REVIEW | Current |
| C02 | b T1/done/a/pass | OPEN T1 | Old candidate |
| C03 | b T1/open/b/pass | OPEN T1 | Unchecked |
| C04 | b T1/done/b/fail | OPEN T1 | Failed |
| C05 | b T1/done/-/- | OPEN T1 | No result |
| C06 | b T2/done/a/pass T1/open/b/pass | OPEN T1,T2 | Two problems |
| C07 | b T1/done/b/pass T2/done/b/pass | REVIEW | All present |
| C08 | b T1/done/b/pass T2/done/a/pass | OPEN T2 | One stale row |
