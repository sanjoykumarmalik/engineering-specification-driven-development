# Order Service

Use PowerShell 7.4+, Java 21 and Maven 3.9.11 in the project root. Run `mvn clean verify` after implementation. The baseline has no behavior tests. PostgreSQL tests require a non-root account. Use `mvn -Pcontainers clean verify` only with a working Docker daemon.

Read the constitution and the chosen feature under `specs` when present. Name the requirement and test before editing Java. Stop on conflicting instructions or missing decisions. Ask before deleting files, changing build dependencies, accessing external services or running migrations against a persistent database. Keep credentials and personal data outside the project. Use synthetic orders only. Work on one task at a time and show the diff and test evidence.
