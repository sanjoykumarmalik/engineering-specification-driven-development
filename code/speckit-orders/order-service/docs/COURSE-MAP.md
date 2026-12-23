# Part XX · Course map

Follow the numbered sessions in [the workshop](WORKSHOP.md). Each session has an observable result. The reference checkout shows the end state. Use an empty repository for generation exercises.

| Crash course | Part XX | What to inspect or reproduce |
| :--- | :--- | :--- |
| 1 · Stack and method | 101 | Explain why a passing receipt test cannot decide the duplicate policy |
| 2 · Installation | 101 | Check JDK, Maven, Git, Python, uv, Docker, VS Code and [extension settings](../.vscode/) |
| 3 · First project | 101 | Generate a wrapper, inspect [YAML](../src/main/resources/application.yml), run the application and commit the baseline |
| 4 · Claude Code | 101 | Review [shared permissions](../.claude/settings.json) and [project instructions](../CLAUDE.md) |
| 5 · Spec Kit | 101 | Inspect [skills](../.claude/skills/) and [PowerShell helpers](../.specify/scripts/powershell/) |
| 6 · Constitution | 102 | Break and restore [the dependency rule](../src/test/java/com/example/orders/LayeringRulesTest.java) |
| 7 · Specify and clarify | 102 | Answer five questions in [feature 001](../specs/001-create-and-list-orders/spec.md) |
| 8 · Planning and analysis | 102 | Compare [the contract](../specs/001-create-and-list-orders/contracts/orders.json) with [the work list](../specs/001-create-and-list-orders/tasks.md) |
| 9 · Implementation | 103 | Trace [the receipt](../specs/001-create-and-list-orders/quickstart.md) from HTTP to PostgreSQL and back |
| 10 · Tests, review and feature 002 | 103–104 | Inspect [test layers](../src/test/java/com/example/orders/) and replay [a cancellation](../specs/002-cancel-order/quickstart.md) |
| 11 · Git and CI | 104 | Review [the workflow](../.github/workflows/verify.yml) and reject an incorrect transition mapping |
| 12 · Troubleshooting | 104 | Reproduce feature selection and distinguish startup, compilation, test and policy failures |
| Appendix · Daily reference | 101–104 | Use the command sequence, prompt cards, project map and official references |

## What differs between the builds

The prebuilt source uses Java 21 and Boot 3.5.7, installed Maven and a native PostgreSQL default. The Java 25 exercise takes a current stable Boot 4 parent and wrapper from Initializr. It needs Docker. Both use com.example.orders, the same two feature contracts and the same acceptance examples. Testcontainers is selectable in the first build and mandatory in the second. The operations profile adds Actuator and optional DevTools. The default build alone supplies no management endpoints.
