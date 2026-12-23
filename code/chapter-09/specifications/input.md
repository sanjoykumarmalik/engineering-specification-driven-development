# Event Contracts and Schema Evolution

One ordered stream per row. Each token is event ID, positive sequence and state separated by slashes, optionally followed by metadata. A second copy must match the exact token. Rejected events are not retained. This is a projection, not a command validator.

[Run the examples](../README.md) · [Decision table](cases.md)
