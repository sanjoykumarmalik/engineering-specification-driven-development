| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | b/p timer/b/p/pass ledger/b/p/pass pilot/b/p/pass | REVIEW | All current |
| C02 | b/p timer/b/p/pass ledger/b/p/pass pilot/b/q/pass | MISSING pilot | Policy changed |
| C03 | b/p timer/a/p/pass ledger/b/p/pass pilot/b/p/pass | MISSING timer | Wrong candidate |
| C04 | b/p timer/b/p/fail timer/b/p/pass | INVESTIGATE timer | Rerun cannot erase failure |
| C05 | b/p pilot/b/p/pass | MISSING ledger,timer | Only combined result |
| C06 | b/p other/b/p/pass | MISSING ledger,pilot,timer | Unrelated work |
| C07 | b/p pilot/b/q/fail timer/b/p/pass ledger/b/p/pass pilot/b/p/pass | REVIEW | Separate old incident |
| C08 | b/p pilot/b/p/fail ledger/b/p/fail | INVESTIGATE ledger,pilot | Multiple current failures |
