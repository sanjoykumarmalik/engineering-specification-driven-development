| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | discover | FOUND | The host finds an approved descriptor for the review adapter |
| C02 | discover incompatible | HELD | The plugin requires a contract version the host cannot interpret |
| C03 | discover negotiate | READY | Both sides select a supported contract and approved capability set |
| C04 | discover negotiate start | RUNNING | The host launches the adapter with a bounded request |
| C05 | discover negotiate start timeout | HELD | The required reviewer exceeds the allotted time |
| C06 | discover negotiate start malformed | HELD | The process returns success with an invalid response body |
| C07 | discover negotiate start finding | BLOCKED | The response identifies a reproducible policy violation |
| C08 | discover negotiate start clean | REVIEW | The response is complete and contains no blocking findings |
| C09 | clean | INVALID | No clean transition from IDLE |
| C10 | discover negotiate start clean timeout | INVALID | No timeout transition from REVIEW |
