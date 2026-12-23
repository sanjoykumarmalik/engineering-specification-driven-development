| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | seed | CURRENT | The system obtains a complete snapshot at sequence 10 |
| C02 | seed repeat | CURRENT | Delivery d10 arrives again with the identical body |
| C03 | seed next | CURRENT | The next contiguous event names the same resource |
| C04 | seed old | CURRENT | An earlier update arrives after a newer revision |
| C05 | seed gap | PAUSED | The feed jumps from revision 11 to revision 14 |
| C06 | seed gap stale | PAUSED | The first repair snapshot is older than the observed gap |
| C07 | seed gap repaired | CURRENT | An authoritative snapshot covers the outstanding revisions |
| C08 | seed collision | QUARANTINE | The same delivery identifier appears with different content |
| C09 | collision | INVALID | No collision transition from EMPTY |
| C10 | seed collision stale | INVALID | No stale transition from QUARANTINE |
