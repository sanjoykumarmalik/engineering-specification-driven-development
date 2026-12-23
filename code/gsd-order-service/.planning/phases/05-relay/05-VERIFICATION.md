# Phase 5 · Verification

- mvn "-Dtest=OrderApiTest#redelivery" test — One simulated lost acknowledgement gives two identical payloads and no third send.

Live broker recovery remains open. The test uses an injected publisher.
