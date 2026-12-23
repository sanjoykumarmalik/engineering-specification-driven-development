## MODIFIED Requirements

### Requirement: Display a pending reminder

The authorized owner view SHALL show the current owner, episode and invited person for an eligible pending offer using the English wording "{owner} still owns {episode}@{revision}. {target} has not accepted."

#### Scenario: Meera is waiting for Ravi

- **WHEN** an eligible pending reminder for E41 with revision 4 owned by Meera and offered to Ravi is displayed
- **THEN** the view shows "Meera still owns E41@4. Ravi has not accepted."

#### Scenario: The actors trade places

- **WHEN** an eligible pending reminder for E41 with revision 4 owned by Ravi and offered to Meera is displayed
- **THEN** the view shows "Ravi still owns E41@4. Meera has not accepted."

#### Scenario: Two names have the same initial

- **WHEN** an eligible pending reminder for E44 with revision 4 owned by Maya and offered to Meera is displayed
- **THEN** the view shows "Maya still owns E44@4. Meera has not accepted."
