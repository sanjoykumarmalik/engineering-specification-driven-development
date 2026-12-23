# Owner reminder

## Purpose

Show the authorized supervisor which open case still needs attention while a handover is pending.

## Requirements

### Requirement: Display a pending reminder

The authorized owner view SHALL show the current owner, episode and invited person for an eligible pending offer using the English wording "{owner} still owns {site}/{episode}@{revision}. {target} has not accepted."

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 at site N with revision 4 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns N/E41@4. Ravi has not accepted."

#### Scenario: The actors trade places

- **WHEN** an eligible pending reminder for E41 at site N with revision 4 owned by Ravi and offered to Meera is displayed
- **THEN** the view shows "Ravi still owns N/E41@4. Meera has not accepted."

#### Scenario: Two names have the same initial

- **WHEN** an eligible pending reminder for E44 at site N with revision 4 owned by Maya and offered to Meera is displayed
- **THEN** the view shows "Maya still owns N/E44@4. Meera has not accepted."

#### Scenario: South has its own E41

- **WHEN** an eligible pending reminder for E41 at site S with revision 7 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns S/E41@7. Ravi has not accepted."

### Requirement: Hide a closed offer

The owner view SHALL hide the reminder when the offer is accepted or withdrawn.

#### Scenario: Accepted offer

- **WHEN** an accepted offer is evaluated
- **THEN** the reminder is hidden

#### Scenario: Withdrawn offer

- **WHEN** a withdrawn offer is evaluated
- **THEN** the reminder is hidden
