# Phase 2 · Verification

- mvn "-Dtest=OrderApiTest#fetch+transitions" test — The missing-order detail distinguishes the route from a missing handler.
- mvn "-Dtest=OrderApiTest#problems" test — The first error identifies lines. Invalid currencies return 400.

Rerun the listed checks on your own revision before signing acceptance.
