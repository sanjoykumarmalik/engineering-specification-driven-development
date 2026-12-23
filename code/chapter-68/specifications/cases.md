| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | baseline | SPECIFIED | The team accepts R17 revision 6 and its counterexamples |
| C02 | baseline implement | SOURCED | A reviewed source tree identifies the change and test fixtures |
| C03 | baseline implement package | BUILT | The build publishes one package with a content identity |
| C04 | baseline implement package mismatch | UNBOUND | A test report identifies a different object with the same release label |
| C05 | baseline implement package attest | VERIFIED | An independent runner records passing results for this object |
| C06 | baseline implement package attest rebuild | UNBOUND | The release job rebuilds the reader and produces different bytes |
| C07 | baseline implement package attest promote | DEPLOYED | The release service selects the verified package for the pilot desk |
| C08 | baseline implement package attest promote observe | CONFIRMED | A runtime observation identifies the active package and configuration |
| C09 | attest | INVALID | No attest transition from IDEA |
| C10 | baseline implement package attest promote observe rebuild | INVALID | No rebuild transition from CONFIRMED |
