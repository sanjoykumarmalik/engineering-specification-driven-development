| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | REM-01 | REM-01 NORTH | First run |
| C02 | REM-01 NORTH | REM-01 NORTH | Repeat |
| C03 | REM-02 | REM-02 | Unrelated |
| C04 | REM-01 NORTH NORTH | CONFLICT | Duplicate marker |
| C05 | REM-010 | REM-010 | Similar ID |
| C06 | X REM-01 Y | X REM-01 Y NORTH | Preserve order |
| C07 | REM-02 NORTH | REM-02 NORTH | Outside scope |
| C08 | NORTH REM-01 | NORTH REM-01 | Managed item already present |
