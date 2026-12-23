# Building a small decision kernel around an explicit contract

Build a small core around a decision whose meaning survives a change of authoring tool. A kernel accepts a versioned record, checks the vocabulary, selects a supported policy and returns a typed disposition. It leaves file discovery, model conversations, issue creation and deployment to adapters. A small interface also makes the forbidden effects easier to name.

## C01 · An adapter reads a declared record version and known encoding

Keep the original reference alongside the decoded record. Reject ambiguous field duplication before constructing a map.

## C02 · A record omits its subject or carries a forbidden field

Produce a stable error category. Never supply a convenient default identity for a missing subject.

## C03 · The record has a subject, policy key and evidence reference

Separate shape validation from the meaning of the requested rule. A syntactically valid key can still name an unavailable policy.

## C04 · The requested policy version is absent from the trusted catalog

Reject the request explicitly. Falling back to the newest available policy could change the question being answered.

## C05 · The host resolves the exact approved policy for this project

Bind configuration and policy identities for the duration of the evaluation. Avoid rereading mutable defaults halfway through.

## C06 · The policy identifies an unresolved requirement

Return a reason the adapter can present without parsing human prose. Keep the raw evidence under the appropriate access controls.

## C07 · The supplied observations meet the selected policy

Return eligibility for review only. Publishing a comment or deploying software requires another authorized component.

## C08 · The caller records the exact decision and input identities

Use a separate persistence boundary so the core can be replayed without performing the original external effect.

