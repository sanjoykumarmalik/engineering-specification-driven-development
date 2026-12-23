| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | PPP PFF FFF | any=2/3 all=1/3 | Different denominators from attempts |
| C02 | PPX | any=1/1 all=0/1 | Test integrity violation |
| C03 | XXX | any=0/1 all=0/1 | All disqualified |
| C04 | PPP PPP | any=2/2 all=2/2 | Stable successes |
| C05 | PFP FPF | any=2/2 all=0/2 | No stable task |
| C06 | PP | INVALID | Incomplete trial |
| C07 | P?F | INVALID | Unknown result |
| C08 | FFF | any=0/1 all=0/1 | No success |
