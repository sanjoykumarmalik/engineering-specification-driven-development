| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | pass | PERFECT | The first eligible trial passes all required checks |
| C02 | fail | NONE | The first eligible trial completes with a wrong decision |
| C03 | pass pass | PERFECT | A further clean attempt also satisfies every check |
| C04 | fail fail | NONE | Another eligible trial fails the same task |
| C05 | pass fail | MIXED | A failure follows one or more successes |
| C06 | fail pass | MIXED | A later attempt succeeds after an earlier failure |
| C07 | pass fail finish | SOMETIMES | The scorer closes a group containing both outcomes |
| C08 | pass finish | ALWAYS | Every eligible run in the completed group passes |
| C09 | fail finish | NEVER | The planned attempts end with no passing result |
| C10 | pass fail pass | MIXED | Another valid run succeeds after both outcomes have occurred |
| C11 | pass fail fail | MIXED | A later eligible run fails in a mixed group |
| C12 | finish | INVALID | No finish transition from EMPTY |
| C13 | fail finish pass | INVALID | No pass transition from NEVER |
