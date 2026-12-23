| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | define | PLANNED | The owner freezes the eligible population and observation period |
| C02 | define blind | HOLD | The expected reporting channel has no reliable coverage |
| C03 | define sample | MEASURED | The collector reconciles observed reviews with the eligible population |
| C04 | define sample exhausted | HOLD | Observed failures exceed the agreed availability allowance |
| C05 | define sample within | HEALTHY | The observed review failures fit the local allowance |
| C06 | define sample within breach | STOPPED | A confirmed scope violation appears before the decision |
| C07 | define sample breach | STOPPED | The incident is confirmed before availability has been assessed |
| C08 | define sample within clear | PILOT | The safety review completes with sufficient coverage and no disqualifying event |
| C09 | blind | INVALID | No blind transition from START |
| C10 | define sample within clear within | INVALID | No within transition from PILOT |
