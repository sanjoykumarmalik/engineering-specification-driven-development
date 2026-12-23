| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N/N/4/4/pending/E41 | SHOW N/E41@4 | Consistent |
| C02 | N/N/4/5/pending/E41 | REFRESH | Newer label |
| C03 | N/N/5/4/pending/E41 | REFRESH | Older label |
| C04 | N/S/4/4/pending/E41 | REJECT | Different site |
| C05 | N/N/5/4/accepted/E41 | HIDDEN | No refresh for terminal |
| C06 | N/S/5/5/withdrawn/E41 | REJECT | Scope first |
| C07 | S/S/10/10/pending/E41 | SHOW S/E41@10 | Second site |
| C08 | N/N/10/2/pending/E41 | REFRESH | Opaque revision |
