# Phase 5 · Design question

A crash after send and before database commit can produce a second delivery. Deduplicate at the consumer in the same transaction as its effect.
