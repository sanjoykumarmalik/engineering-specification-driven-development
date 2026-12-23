# Running a mandatory review extension inside a host

Treat the boundary between host and extension as a product interface. Agree on the supported contract version, request identity, result vocabulary, time budget and failure response. Keep progress on a separate diagnostic channel. A required reviewer that cannot answer leaves work on hold. An advisory extension can have another policy if its absence is made visible.

## C01 · The host finds an approved descriptor for the review adapter

Resolve the executable from a trusted catalog. Inspect the requested capabilities before granting access to the project.

## C02 · The plugin requires a contract version the host cannot interpret

Stop before launch and report both versions. A permissive fallback could reinterpret a refusal as an empty result.

## C03 · Both sides select a supported contract and approved capability set

Persist the negotiated version with the request. A plugin update between discovery and launch should require a new comparison.

## C04 · The host launches the adapter with a bounded request

Supply only the reviewed input and a deadline. Send progress to a diagnostic stream that cannot corrupt the response.

## C05 · The required reviewer exceeds the allotted time

Stop waiting for a verdict, arrange cancellation and prevent late output from becoming the current answer. Check for leftover effects.

## C06 · The process returns success with an invalid response body

Validate the request identity and closed result vocabulary. A process exit code cannot supply a missing decision.

## C07 · The response identifies a reproducible policy violation

Preserve the finding and its witness. Route the defect to the change author rather than treating it as runner downtime.

## C08 · The response is complete and contains no blocking findings

Make the result available to the reviewer alongside scope and timing. Further approvals remain independent of the adapter.

