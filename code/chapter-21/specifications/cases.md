| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | empty | MISSING_CORE | Clean repository |
| C02 | core | MISSING_METHOD | Partial installation |
| C03 | core method | SETUP | Copied skills alone |
| C04 | core method mixed config scripts visible | CHECK_SCOPE | Investigate competing roots |
| C05 | core method config | REPAIR | No scripts |
| C06 | core method config scripts | RELOAD | Session cannot see skills |
| C07 | core method config scripts visible | PROBE | Try the controlled task |
| C08 | core method scripts visible | SETUP | Missing project answers |
