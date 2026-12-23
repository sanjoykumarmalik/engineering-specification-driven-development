# Owner reminder

## Purpose

Show the authorized supervisor which open case still needs attention while a handover is pending.

## Requirements

### Requirement: Display a pending reminder

The owner view SHALL show SHOW- followed by the first letter of the current owner's display name when a pending reminder is visible.

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 is displayed to Meera
- **THEN** the view shows SHOW-M

### Requirement: Hide a closed offer

The owner view SHALL hide the reminder when the offer is accepted or withdrawn.

#### Scenario: Accepted offer

- **WHEN** an accepted offer is evaluated
- **THEN** the reminder is hidden

#### Scenario: Withdrawn offer

- **WHEN** a withdrawn offer is evaluated
- **THEN** the reminder is hidden
