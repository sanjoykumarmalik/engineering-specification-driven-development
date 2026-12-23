| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | api/a/a | CURRENT | Matched source |
| C02 | api/a/- | REFRESH api | Missing map |
| C03 | desk/b/a | REFRESH desk | Old observation |
| C04 | desk/b/a api/c/- | REFRESH api,desk | Two stale areas |
| C05 | api/a/a desk/b/b | CURRENT | Independent revisions |
| C06 | queue/v10/v1 | REFRESH queue | Prefix differs |
| C07 | desk/a/b | REFRESH desk | A map from another branch |
| C08 | api/a/a desk/b/- | REFRESH desk | Selective refresh |
