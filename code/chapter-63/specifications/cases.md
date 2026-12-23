| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | inventory | LISTED | A support report contains text, an image and a linked trace |
| C02 | inventory restricted | LOCAL | The reproduction depends on an unapproved private attachment |
| C03 | inventory synthesize | DRAFT | Two fictional supervisors reproduce the shared initial |
| C04 | inventory synthesize inspect | CLEARED | A reviewer checks the final input and the intended destination |
| C05 | inventory synthesize inspect append | DIRTY | A colleague adds a raw stack trace after review |
| C06 | inventory synthesize inspect append rebuild | DRAFT | The engineer recreates a minimal trace from synthetic inputs |
| C07 | inventory synthesize inspect release | SENT | The approved example is made available in the permitted workspace |
| C08 | inventory synthesize inspect release review | FINISHED | The response is inspected before inclusion in a public issue |
| C09 | append | INVALID | No append transition from RAW |
| C10 | inventory synthesize inspect release review synthesize | INVALID | No synthesize transition from FINISHED |
