# Durable Execution and Recovery

SAVE records a single durable intention. LOST and ACK both reach the receiver but only ACK confirms locally. CRASH is a logical boundary retaining all modeled durable facts. Output is state/attempts/accepted effects. No real persistence is involved.

[Run the examples](../README.md) · [Decision table](cases.md)
