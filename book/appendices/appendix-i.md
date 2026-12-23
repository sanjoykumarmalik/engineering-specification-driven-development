# Appendix I · Extension patterns and their failure modes

[Book contents](../contents.md) · [Previous appendix](appendix-h.md) · [Next appendix](appendix-j.md)

An author forgets a refusal example. The task planner proceeds without it. A checker accepts two unrelated case IDs. Three different failures have appeared. Adding the same paragraph to every prompt will address only the first one, and even there you need a way to observe its effect.

## I.1 Locate the failure

![Choosing the extension from the point of failure](../images/appendices/selection.png)

*Figure I.1 · Start with the decision that was lost. Each intervention has a different control experiment.* [Mermaid source](../images/appendices/selection.mmd)

Ask the owner for one bad artifact that the present workflow accepts. Keep it as a fixture. Ask for one good artifact the change must continue to accept. The second request often narrows the proposed extension more than a lengthy design discussion.

## I.2 Pattern catalog

| Pattern | Apply when | Demonstrate | Typical failure |
| :--- | :--- | :--- | :--- |
| Scoped instruction | A rule concerns one authoring activity | Inspect intended and unintended recipients | Guidance leaks into unrelated artifacts |
| Interview insertion | A decision occurs too late | Compare the effective question sequence | The right question arrives after estimation |
| Template override | Several authors omit a field | Generate a new document from the override | A replacement masks upstream changes |
| Plan refinement | A generated plan needs a predictable edit | Run twice and compare an unrelated plan | Duplicate or misplaced text |
| Artifact prerequisite | Work starts without a needed input | Remove the input and observe the blocked step | An empty or incorrect file unlocks work |
| Semantic checker | Structurally valid content can be wrong | Reverse a witness pair | Checker and artifact share the same mistake |
| Adapter | Two workflows must exchange a decision | Translate positive and adverse fixtures | Meaning disappears while headings survive |
| Service authorization | A request can produce a real effect | Change the target after approval | The caller can confer its own authority |

### Pattern 1 · Scope the question

Use a project fact when every artifact needs it. Use an artifact rule when one writer can act on it. In the OpenSpec example the project scope reaches five artifacts while scenario preservation belongs to specs. Test an unrelated recipient as well. A broad instruction can appear correct in a positive-only test.

### Pattern 2 · Change the interview

An interview sequence is part of the behavior. BMAD's ownership question should appear while the team is discussing invariants. Compare the effective order before and after installation. Keep a fixture where appending the question would be too late. See the [Chapter 30 examples](../chapter-30.md).

### Pattern 3 · Replace the starting document

Use a project template when the missing field should appear every time an author begins a relevant feature. Retain the original base and local change. After an upgrade, resolve the upstream template with the override removed in a copy. Review what the local replacement would hide. The [Spec Kit rehearsal](appendix-g.md) checks both creation and removal.

### Pattern 4 · Refine only known inputs

A refinement writes to material another tool generated. Define the permitted location, recognized format, selection rule and expected effect of a second invocation. For North the same plan reaches a stable result after the first insertion. A malformed verification section should produce an explanation and leave the file unchanged. See [Appendix E](appendix-e.md).

### Pattern 5 · Make a prerequisite explicit

A missing artifact is a scheduling problem. Add a dependency only when a later author genuinely consumes the earlier output. A plan cannot depend on an execution receipt for work that has yet to begin. Use an evidence plan before implementation and a run record afterward. If the dependency graph loops, look for two different meanings hidden behind one artifact name.

### Pattern 6 · Check the decision independently

A pair of witnesses can be present in the wrong order. Inspect the approved mapping, then execute the actual fixtures. Keep the approval inventory separate from the generated register. When the catalog expands, test the previous register against the new policy. Decide which in-flight changes must migrate before enforcing the new rule.

### Pattern 7 · Translate with a loss policy

A shared record should name the information a consumer needs, the source revision and the conditions that must halt translation. The Chapter 77 reader accepts the book's explicit Binding lines. An arbitrary story with a quotation containing those words is outside its safe input format. Generalizing the reader requires a new contract and corresponding adversarial examples.

### Pattern 8 · Enforce authority at the service

A prompt can ask an assistant to stop before publishing. The publishing service must still establish who may send which content to which destination. Recheck the staged subject and permission before the effect. Keep a receipt. Changing the destination should invalidate the earlier decision even if the summary itself is untouched.

## I.3 A worked selection

North wants every display feature to demonstrate one refusal before review. First add a question to the authoring surface. Use a reviewer to observe whether the supplied case reaches the intended branch. If authors repeatedly plan work without deciding on the witness, make the evidence plan a prerequisite. If plausible wrong pairs pass, introduce the independent checker.

Keep the adoption decision separate at each stage. A team that already produces good cases may need only the checker. A team with a reliable independent verification service may need better timing during discovery. An extension creates an ongoing obligation to maintain fixtures, version compatibility and recovery.

## I.4 When a fork earns its cost

Before forking, identify the missing capability in an upstream-supported configuration or adapter. Record the baseline version and the smallest behavior you cannot express. Keep upstream changes distinguishable from local changes. The OpenSpec example forks one workflow schema inside a project. Maintaining a replacement distribution would create a much wider support obligation.

Practice retirement while the extension still works. Disable it in an isolated copy, regenerate a known artifact and inspect existing work. If new upstream behavior now supplies the same safeguard, compare its diagnostics and migration effects. Remove the customization only after the needed behavior has survived an independent control. Use the [extension agreement](../../companion/templates/extension.md) to preserve the decision.

[Book contents](../contents.md) · [Previous appendix](appendix-h.md) · [Next appendix](appendix-j.md)
