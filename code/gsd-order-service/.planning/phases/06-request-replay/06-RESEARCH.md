# Phase 6 · Design question

A transaction-scoped advisory lock serializes each pair under PostgreSQL READ COMMITTED. An expired record is deleted lazily on reuse.
