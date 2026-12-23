# Appendix J · Adoption readiness and the pilot decision

[Book contents](../contents.md) · [Previous appendix](appendix-i.md) · [Next appendix](appendix-k.md)

A team reports that its new workflow drafts a feature in twenty minutes. The reviewer spends eighty minutes correcting it. Another team reports a slower draft but almost no returns. Which team should expand? Until you know the starting workload, the effort at both ends and which mistakes escaped, either answer would be a guess.

This appendix provides a pilot worksheet and a small Java program for checking whether a review packet can proceed. All thresholds, file labels and decisions are examples for North. Adapt them to the consequences of your own system.

## J.1 Agree on the evidence before recruiting a cohort

| Key | What the reviewer needs | Example of insufficient evidence |
| :--- | :--- | :--- |
| scope | A bounded group, decision and exclusion list | “All engineering teams eventually” |
| owner | A person or role authorized to stop the pilot and arrange recovery | An unattended mailing list |
| isolation | A successful control and a rejected cross-scope case | Two customers with different local IDs only |
| refusal | A demonstrated adverse case that reaches the intended branch | A screenshot with no message and no reason |
| recovery | A rehearsed restoration and accounting for intervening work | A package downgrade with no project reopened |
| support | An on-duty owner, escalation path and tested handover | The original author promises to help |

A missing observation is open. An observed failure is a failure. Do not turn a failed isolation test into a low numerical score that strong documentation can offset.

![Readiness decision flow](../images/appendices/readiness.png)

*Figure J.1 · Structural errors, adverse evidence and missing evidence have different outcomes. Only the owner can authorize a pilot.* [Mermaid source](../images/appendices/readiness.mmd)

## J.2 Exercise the register

The classroom format is UTF-8 text, one record per line, three fields separated by actual tab characters, no heading. Each row contains a known key, a lowercase status and a nonblank reference. The demonstration references are fictional labels. Replace them with retrievable, access-controlled references in an actual review.

The [complete register](../../companion/readiness/review.tsv) illustrates the format.

```text
scope	pass	pilot-brief
owner	pass	duty-roster
isolation	pass	collision-test
refusal	pass	reversed-pair
recovery	pass	restore-run
support	pass	handover-note
```

The [checker](../../companion/readiness/Readiness.java) checks record shape and the declared status. It cannot establish that a referenced test exists or that a person approved it. Keep evidence verification independent.

```java
import java.nio.file.*;
import java.util.*;

public final class Readiness {
    private static final List<String> required = List.of(
        "scope", "owner", "isolation", "refusal", "recovery", "support");

    static String decide(List<String> rows) {
        var seen = new HashSet<String>();
        var failed = new TreeSet<String>();
        var pending = new TreeSet<>(required);
        for (var row : rows) {
            String[] p = row.split("\t", -1);
            if (p.length != 3 || !required.contains(p[0]) || !seen.add(p[0])
                    || p[2].isBlank() || p[2].equals("-")) return "INVALID";
            switch (p[1]) {
                case "pass" -> pending.remove(p[0]);
                case "fail" -> failed.add(p[0]);
                case "open" -> { }
                default -> { return "INVALID"; }
            }
        }
        if (!failed.isEmpty()) return "STOP " + String.join(",", failed);
        if (!pending.isEmpty()) return "HOLD " + String.join(",", pending);
        return "REVIEW";
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Supply one TSV file");
        String result = decide(Files.readAllLines(Path.of(args[0])));
        System.out.println(result);
        if (!result.equals("REVIEW")) System.exit(result.equals("INVALID") ? 2 : 1);
    }
}
```

Run the five supplied controls from the repository root with JDK 21. Each invocation starts a new JVM. The outer verification script also checks the expected exit statuses.

```powershell
$base = '.\companion\readiness'
foreach ($case in 'review','hold','stop','duplicate','missing') {
    $outcome = java "$base/Readiness.java" "$base/$case.tsv"
    $status = $LASTEXITCODE
    "$case | $outcome | exit $status"
}
```

| Fixture | Expected output | Exit | Interpretation |
| :--- | :--- | :--- | :--- |
| [review.tsv](../../companion/readiness/review.tsv) | REVIEW | 0 | All six declarations pass. Inspect their evidence. |
| [hold.tsv](../../companion/readiness/hold.tsv) | HOLD support | 1 | A handover remains open. |
| [stop.tsv](../../companion/readiness/stop.tsv) | STOP isolation | 1 | A required control failed. |
| [duplicate.tsv](../../companion/readiness/duplicate.tsv) | INVALID | 2 | Two owner rows make the packet ambiguous. |
| [missing.tsv](../../companion/readiness/missing.tsv) | HOLD recovery,support | 1 | Required rows are absent. |

An explicit failure takes precedence over an open item in a well-formed file. A malformed record makes the packet invalid. Preserve every known incident even if the file itself needs repair. A missing file or runtime exception is a runner failure. Check both the process status and the expected diagnostic.

## J.3 Compare the work from intake to acceptance

Suppose each period contains ten comparable changes. The following numbers are illustrative.

| Activity | Baseline minutes per change | Pilot minutes per change | Difference over ten changes |
| :--- | :--- | :--- | :--- |
| Drafting | 60 | 20 | 400 minutes saved |
| Review | 30 | 80 | 500 minutes added |
| Total direct effort | 90 | 100 | 100 minutes added |

The apparent drafting gain is real. The end-to-end effort increased by about 11.1 percent. With 600 available reviewer minutes in the period and 800 minutes of demand, 200 minutes of review work must be absorbed elsewhere or remain outstanding. The table does not tell us the lead time for a particular change. Measure actual arrival, wait and acceptance times separately.

For the follow-up trial, retain one authoritative decision and remove duplicate descriptions. Ask reviewers to classify each return as unclear intent, missing observation, wrong implementation or tool failure. Compare the mix of work, unfinished items, oldest waiting item and support effort. Count training separately so that the sponsor can distinguish setup costs from steady-state costs.

## J.4 Run the decision meeting

Give the receiving team a case it did not author. Ask it to reproduce one refusal, identify the responsible owner and recover the previous working version. Record where it needed the original author. An observed gap in handover should affect the support status even if every executable check passed.

Use the [pilot worksheet](../../companion/templates/pilot.md) to write the actual recommendation.

- **Stop** when a mandatory adverse condition is observed. Preserve the affected evidence and assign recovery.
- **Hold** when observation is incomplete or the owner cannot establish the scope of exposure.
- **Revise** when safeguards hold but the intervention moves too much work into a downstream queue.
- **Expand narrowly** when the evidence supports a named next cohort, with an explicit review date and rollback owner.

For the numerical example, North would revise the workflow before expanding. Even a register returning REVIEW cannot justify spending reviewer capacity the organization does not have. See [Chapter 79](../chapter-79.md) for the second-cohort design.

[Book contents](../contents.md) · [Previous appendix](appendix-i.md) · [Next appendix](appendix-k.md)
