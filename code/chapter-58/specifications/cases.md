| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | north kit standard | PROJECT north | Local wins |
| C02 | - kit standard | PRESET kit | Preset restored |
| C03 | - - standard | CORE standard | Factory default |
| C04 | bad kit standard | REPAIR PROJECT | Broken local |
| C05 | - bad standard | REPAIR PRESET | Invalid preset |
| C06 | north bad standard | PROJECT north | Shadowed defect |
| C07 | - - bad | REPAIR CORE | Bad fallback |
| C08 | - - - | MISSING | No source |
