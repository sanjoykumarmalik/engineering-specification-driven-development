# OrderFlow · BMAD workshop

This is a self-contained Spring Boot starter with a deliberate stock defect. Open the folder containing this file in VS Code. Use synthetic data in a disposable copy. The Maven exercise needs JDK 21, Maven 3.9.11, PowerShell 7.4+, Git and a non-root account. Allow dependency downloads. No model account is required for the reproducible exercise.

## Project structure

The directory list below matches the unpacked workshop. The local BMAD installation adds `_bmad/` and `.claude/skills/` beside `_bmad-output/`. Maven creates `target/` when you build.

- `_bmad-output/`
  - `epic-placement/`
    - `tickets/`
      - `story-reserve-all.md`
      - `tickets.toml`
    - `epic-placement.md`
  - `implementation-artifacts/`
    - `2-2-atomic-stock-reservation.md`
    - `review-2-2.md`
    - `sprint-status.yaml`
  - `planning-artifacts/`
    - `ADR-003.md`
    - `architecture.md`
    - `brief.md`
    - `epics.md`
    - `prd.md`
    - `readiness.md`
  - `project-context.md`
- `docs/`
  - `2-2.patch`
- `src/`
  - `main/`
    - `java/`
      - `com/`
        - `example/`
          - `orderflow/`
            - `api/`
              - `OrderAdvice.java`
              - `OrderController.java`
            - `application/`
              - `OrderService.java`
              - `Refusal.java`
            - `config/`
              - `SecurityConfig.java`
            - `model/`
              - `Line.java`
              - `OrderView.java`
            - `persistence/`
              - `OrderStore.java`
              - `Stock.java`
              - `StockRepository.java`
            - `OrderFlowApplication.java`
    - `resources/`
      - `db/`
        - `migration/`
          - `V1__schema.sql`
      - `application.properties`
  - `test/`
    - `java/`
      - `com/`
        - `example/`
          - `orderflow/`
            - `ArchitectureTest.java`
            - `OrderFlowTest.java`
            - `TestDatabase.java`
    - `resources/`
      - `mockito-extensions/`
        - `org.mockito.plugins.MockMaker`
- `.gitignore`
- `CLAUDE.md`
- `README.md`
- `inspect-epic.ps1`
- `pom.xml`
- `verify-story.ps1`

## Follow the decision

1. Read [project-context.md](_bmad-output/project-context.md) and the [Claude Code entry point](CLAUDE.md).
2. Compare the [brief](_bmad-output/planning-artifacts/brief.md), [PRD](_bmad-output/planning-artifacts/prd.md), [architecture](_bmad-output/planning-artifacts/architecture.md) and [ADR-003](_bmad-output/planning-artifacts/ADR-003.md).
3. Open [epics.md](_bmad-output/planning-artifacts/epics.md). Find E2, then [the placement epic](_bmad-output/epic-placement/epic-placement.md), [ticket entries](_bmad-output/epic-placement/tickets/tickets.toml) and [refined story](_bmad-output/epic-placement/tickets/story-reserve-all.md).
4. Read the [readiness decision](_bmad-output/planning-artifacts/readiness.md), [sprint snapshot](_bmad-output/implementation-artifacts/sprint-status.yaml) and [Story 2.2](_bmad-output/implementation-artifacts/2-2-atomic-stock-reservation.md).
5. Reproduce the defect, implement one change and compare your observations with the [review](_bmad-output/implementation-artifacts/review-2-2.md).

## Rehearse a change

Run these commands from a fresh copy. The first check expects a Maven failure. Inspect the assertion messages before continuing. The answer patch is for independent reproduction. Skip both git apply commands if you implement the fix yourself.

```powershell
git init
if ($LASTEXITCODE) { throw 'Git initialization failed' }
pwsh -NoProfile -File ./verify-story.ps1 -Stage Starter
if ($LASTEXITCODE) { throw 'Inspect the starter first' }
git apply --check docs/2-2.patch
if ($LASTEXITCODE) { throw 'Patch does not match this starter' }
git apply docs/2-2.patch
if ($LASTEXITCODE) { throw 'Patch application failed' }
mvn clean
if ($LASTEXITCODE) { throw 'Clean failed' }
pwsh -NoProfile -File ./verify-story.ps1 -Stage Candidate
if ($LASTEXITCODE) { throw 'Inspect candidate failures' }
```

## Live BMAD route

Use another fresh copy, keeping the answer patch and review outside the assistant's workspace for a blind exercise. Review local installation choices and preserve existing instructions. The following installation targets the book's BMAD 7.2.1 baseline and needs Node, npm, uv, a Python 3.11+ command named python and Claude Code. Inspect the installed skills before using the prompts in Chapters 81–83.

```powershell
npx bmad-method@7.2.1 install -m method -t claude-code --copy --no-telemetry -y
if ($LASTEXITCODE) { throw 'Check installation' }
pwsh -NoProfile -File ./inspect-epic.ps1
if ($LASTEXITCODE) { throw 'Review the initial ticket tree' }
```

The book supplies the two artifact folders for human review. The installed ticket tool reads the separate epic-placement directory. The sprint YAML is an opening snapshot. Do not synchronize two competing trackers. If you work live, use the configured ticket store as the source of current state. The optional inspection script checks only the initial exercise state.

Ask the PM to review the PRD, the architect to challenge ADR-003, the product owner to inspect entry 2 and Build to propose a one-file repair. Review workflow permissions and commit behavior before proceeding. Keep generated workflow files and status changes separate from the implementation diff. A local trace checks structure and coverage declarations. It cannot certify story acceptance.
