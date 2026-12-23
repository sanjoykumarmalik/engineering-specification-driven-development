| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N/E41/Meera | 201#1 jobs=1 | One accepted instruction |
| C02 | N/E41/Meera/lost N/E41/Meera | ?,200#1 jobs=1 | Lost response followed by faithful replay |
| C03 | N/E41/Meera/lost N/E41/Ravi | ?,409 jobs=1 | A shift change cannot rebind the first request |
| C04 | N/E41/Meera N/E41/Meera N/E41/Meera | 201#1,200#1,200#1 jobs=1 | Retries reuse the receipt |
| C05 | N/E41/Meera S/E41/Ravi | 201#1,201#2 jobs=2 | Independent tenant namespaces |
| C06 | N/E41/Meera N/E42/Meera | 201#1,201#2 jobs=2 | A new episode has a new intention |
| C07 | N/E41/Meera N/E41/Ravi N/E41/Meera | 201#1,409,200#1 jobs=1 | Conflict leaves original receipt intact |
| C08 | N/E41/Ravi/lost N/E41/Ravi/lost N/E41/Ravi | ?,?,200#1 jobs=1 | Several lost responses |
