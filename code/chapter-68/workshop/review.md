# Linking an installed package to a reviewed requirement

Model provenance as a chain of claims about identifiable subjects. A requirement revision informs an implementation. A build produces a particular artifact from recorded inputs. A verification result applies to that artifact and its test policy. Deployment should select the verified object and record the actual target. A friendly version label remains useful for conversation.

## C01 · The team accepts R17 revision 6 and its counterexamples

Give the normative decision a retrievable identity. Keep the earlier revision available for comparison during incident review.

## C02 · A reviewed source tree identifies the change and test fixtures

Record the complete source revision and the relevant dependency controls. A link to the latest branch is insufficient for later replay.

## C03 · The build publishes one package with a content identity

Save the selected inputs, builder identity and output reference. Protect the relationship independently of the display name.

## C04 · A test report identifies a different object with the same release label

Block promotion until the tested subject can be identified. Comparing only the label would accept both packages.

## C05 · An independent runner records passing results for this object

Check the runner, test revision and reviewed scope alongside the content identity. A digest by itself says nothing about behavior.

## C06 · The release job rebuilds the reader and produces different bytes

The new object needs its own established evidence even when the source revision matches. Preserve both build records.

## C07 · The release service selects the verified package for the pilot desk

Check the target and environment configuration separately. The same code can behave differently under another policy profile.

## C08 · A runtime observation identifies the active package and configuration

Compare intended and observed deployment identities. Keep a record of partial rollout if workers report different versions.

