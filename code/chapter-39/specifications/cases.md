| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | b/b/pass/b/pass | REVIEW | Consistent evidence |
| C02 | b/a/pass/b/pass | RETEST | Old automation |
| C03 | b/b/pass/a/pass | REPLAY | Old demonstration |
| C04 | b/b/fail/b/pass | REPAIR | Automated failure |
| C05 | b/b/pass/b/fail | INVESTIGATE | Operator disputes result |
| C06 | b/b/pass/-/- | REPLAY | No observation |
| C07 | b/-/-/-/- | RETEST | Start with checks |
| C08 | b/b/fail/a/pass | REPAIR | Repair before new demonstration |
