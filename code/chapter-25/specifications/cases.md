| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | offer/M/3/R | OFFERED owner=M pending=R v4 | Keep responsibility until acceptance |
| C02 | offer/M/3/R accept/R/4 | OFFERED,ACCEPTED owner=R pending=- v5 | Named recipient |
| C03 | offer/M/3/R accept/A/4 | OFFERED,DENIED owner=M pending=R v4 | Different colleague |
| C04 | offer/M/3/R accept/R/3 | OFFERED,STALE owner=M pending=R v4 | Stale snapshot |
| C05 | offer/R/3/M | DENIED owner=M pending=- v3 | Only the owner offers |
| C06 | accept/R/3 | DENIED owner=M pending=- v3 | No outstanding offer |
| C07 | offer/M/3/R offer/M/4/A | OFFERED,DENIED owner=M pending=R v4 | Cannot silently retarget |
| C08 | offer/M/3/R accept/A/4 accept/R/4 | OFFERED,DENIED,ACCEPTED owner=R pending=- v5 | Denial leaves offer usable |
| C09 | offer/M/3/R accept/R/4 accept/R/4 | OFFERED,ACCEPTED,STALE owner=R pending=- v5 | Old revision after acceptance |
| C10 | offer/M/3/R accept/R/4 offer/R/5/A | OFFERED,ACCEPTED,OFFERED owner=R pending=A v6 | Next transfer |
