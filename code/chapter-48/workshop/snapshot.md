## Purpose

Prevent a supervisor from seeing a pending label drawn from another site or revision.

## ADDED Requirements

### Requirement: Check the reminder snapshot

For an authorized and correlated episode the snapshot reader SHALL reject a site mismatch first, suppress a closed offer next, and release a pending label only on equal revisions. It SHALL request a refresh for unequal pending revisions.

#### Scenario: A second site reuses an episode

- **WHEN** the offer belongs to N and the proposed label belongs to S
- **THEN** reject the pair without disclosing a label

#### Scenario: Withdrawal wins

- **WHEN** a same-site offer is withdrawn and its label is stale
- **THEN** hide the reminder

#### Scenario: Coherent pending view

- **WHEN** N and N both refer to pending E41 at revision 4
- **THEN** release N/E41@4 to the authorized formatter

#### Scenario: Projection leads the offer

- **WHEN** the pending offer at N is at revision 4 and its label at N is at 5
- **THEN** request a refresh without displaying either version

#### Scenario: Projection trails the offer

- **WHEN** the pending offer at N is at revision 5 and its label at N is at 4
- **THEN** request a refresh without displaying either version
