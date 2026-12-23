| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | specify | AGREED | The desk owner accepts the pending, withdrawal and wrong-tenant examples |
| C02 | specify extend | CONFIGURED | The framework adds a paired evidence obligation to the review |
| C03 | specify extend verify | TESTED | The candidate passes boundary, workflow and display observations |
| C04 | specify extend verify stale | HOLD | The deployment subject differs from the object that passed |
| C05 | specify extend verify approve | APPROVED | An independent reviewer accepts the same build and limited scope |
| C06 | specify extend verify approve launch | PILOT | The exact approved build reaches the selected desks |
| C07 | specify extend verify approve launch leak | STOPPED | The isolation exercise reveals an unauthorized reference |
| C08 | specify extend verify approve launch accept | ACCEPTED | The agreed tests and operator review succeed for the pilot scope |
| C09 | accept | INVALID | No accept transition from IDEA |
| C10 | specify extend verify approve launch accept verify | INVALID | No verify transition from ACCEPTED |
