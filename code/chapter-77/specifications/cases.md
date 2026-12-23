| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | identify | KNOWN | The adapter recognizes a supported artifact family and version |
| C02 | identify parse | EXTRACTED | The reader finds a requirement, its source span and two observations |
| C03 | identify parse ambiguous | REJECTED | Two clauses claim the same requirement identity |
| C04 | identify parse map | MAPPED | The adapter creates a shared record with explicit polarity |
| C05 | identify parse map loss | REJECTED | A source qualification cannot be represented by the target |
| C06 | identify parse map compare | CHECKED | The normalized record agrees with the reviewed golden fixture |
| C07 | identify parse map compare emit | READY | The host accepts a versioned review request |
| C08 | identify parse map compare emit upgrade | STALE | A changed adapter revises the interpretation of refusals |
| C09 | ambiguous | INVALID | No ambiguous transition from SOURCE |
| C10 | identify parse map compare emit upgrade upgrade | INVALID | No upgrade transition from STALE |
