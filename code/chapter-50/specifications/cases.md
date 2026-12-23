| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | a a b absent | ELIGIBLE | Unchanged base |
| C02 | a b b match | RECORDED | Both observations |
| C03 | a b b absent | CHECK_HISTORY | Content without record |
| C04 | a c b absent | REBASE | Concurrent change |
| C05 | a a b match | INVESTIGATE | Record without content |
| C06 | a c b match | INVESTIGATE | Later change possible |
| C07 | a b b other | INVESTIGATE | Wrong archive |
| C08 | a a b other | INVESTIGATE | Different subject |
