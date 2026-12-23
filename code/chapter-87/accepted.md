# Stock allocation

## Purpose

Select the first stock refusal for a valid authorized OrderFlow placement.

## Requirements

### Requirement: Evaluate a line

OrderFlow SHALL evaluate distinct SKU lines in ascending ASCII order. For each line it SHALL refuse missing or inactive stock with 422 before considering quantity, then refuse insufficient stock with 409. It SHALL identify the first failing SKU and stop.

#### Scenario: Inactive and insufficient

- **WHEN** inactive A has zero available and one is requested
- **THEN** the outcome is 422 with SKU A

#### Scenario: Earlier shortage

- **WHEN** B is unknown and A has too little even though B appears first in the request
- **THEN** the outcome is 409 for insufficient A

### Requirement: Roll back refusal

A refused placement SHALL leave stock unchanged by this attempt and create no order, lines or event.

#### Scenario: Late shortage

- **WHEN** A qualifies and B is short
- **THEN** this attempt reserves neither SKU and leaves no order or event
