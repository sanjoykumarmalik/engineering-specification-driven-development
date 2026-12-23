# Building an External Review Adapter for GSD Core

Each observation is process-result/payload/verdict/issue-count. The outer process records ok, timeout or error. A decoder classifies the body as json or bad. The remaining fields are pre-extracted test values. This consumer is a stricter local policy for a narrow review.

[Run the examples](../README.md) · [Decision table](cases.md)
