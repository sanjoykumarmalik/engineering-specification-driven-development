# Translating local artifacts into a common review request

Treat each adapter as a translator with a declared loss policy. Preserve source location, revision, requirement identity, polarity, observable outcome and authority. A canonical record should carry what downstream decisions actually need. Keep the source document for context the shared representation cannot express.

## C01 · The adapter recognizes a supported artifact family and version

Choose the mapping deliberately. A familiar filename alone is weak evidence of the format that produced it.

## C02 · The reader finds a requirement, its source span and two observations

Retain source anchors and revision identity. Reordering a document should not silently bind an observation to its neighbor.

## C03 · Two clauses claim the same requirement identity

Report both locations and request a human decision. Last-write-wins would make document order determine policy.

## C04 · The adapter creates a shared record with explicit polarity

Preserve the distinction between a prohibition and the successful test that demonstrates it. Keep positive and negative bindings ordered.

## C05 · A source qualification cannot be represented by the target

Reject a material omission even when the target schema validates. Include the affected source location in the diagnostic.

## C06 · The normalized record agrees with the reviewed golden fixture

Compare meaning-bearing fields and preserve original provenance separately. Byte-for-byte equality across formats is rarely the right goal.

## C07 · The host accepts a versioned review request

Make repeated conversion deterministic for the same source, adapter and policy. Keep timestamps outside the canonical decision content.

## C08 · A changed adapter revises the interpretation of refusals

Replay both valid and deliberately inverted examples before carrying old evidence into the new interpretation.

