| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | package | SEALED | The release job assembles the host, templates and approved adapters |
| C02 | package verify | TESTED | The compatibility suite covers fresh projects and older records |
| C03 | package verify unsafe | HOLD | The previous reader cannot recover a migrated open project |
| C04 | package verify pilot | CANARY | One representative desk installs the exact tested bundle |
| C05 | package verify pilot regression | ROLLBACK | The pilot loses a required refusal in generated work |
| C06 | package verify pilot regression restore | RESTORED | The previous package and compatible project snapshot are reopened |
| C07 | package verify pilot accept | RELEASED | The cohort completes the agreed exposure window without a blocking regression |
| C08 | package verify pilot accept retire | RETIRED | The supported migration period ends and remaining consumers are accounted for |
| C09 | accept | INVALID | No accept transition from DEV |
| C10 | package verify pilot accept retire verify | INVALID | No verify transition from RETIRED |
