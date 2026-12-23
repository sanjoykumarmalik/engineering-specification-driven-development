| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | off/inherit/normal/absent | OFF | No request |
| C02 | on/inherit/normal/ready | REFINE | Team default |
| C03 | off/enable/normal/ready | REFINE | One run |
| C04 | on/skip/normal/ready | SKIP | Explicit exception |
| C05 | on/enable/gaps/ready | GAP_FLOW | Gap work excluded |
| C06 | on/inherit/normal/absent | CHECK_SCRIPT | Missing path |
| C07 | off/enable/normal/broken | CHECK_SCRIPT | Broken executable |
| C08 | off/skip/normal/absent | SKIP | No path needed |
