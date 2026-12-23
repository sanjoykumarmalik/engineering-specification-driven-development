import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public final class MatrixChecks {
    private static int checks, failures;

    // Reach each source state through public events, independently of the table cells.
    private static LabelGate arrange(int revision, LabelGate.Phase phase) {
        var gate = new LabelGate();
        if (revision == 9) gate.apply(LabelGate.Event.CORRECT, 8);
        if (phase != LabelGate.Phase.QUEUED) gate.apply(LabelGate.Event.CLAIM, revision);
        switch (phase) {
            case UNCERTAIN -> gate.apply(LabelGate.Event.TIMEOUT, revision);
            case HELD -> gate.apply(LabelGate.Event.CORRECT, revision);
            case PRINTED, RELEASED -> {
                gate.apply(LabelGate.Event.PRINT_OK, revision);
                if (phase == LabelGate.Phase.RELEASED) gate.apply(LabelGate.Event.RELEASE, revision);
            }
            case QUEUED, CLAIMED -> { }
        }
        return gate;
    }

    private static void check(int revision, LabelGate.Phase phase, LabelGate.Event event,
                              int supplied, String cell) {
        checks++;
        var gate = arrange(revision, phase);
        var start = new LabelGate.Snapshot(revision, phase);
        String name = revision + "/" + phase + " " + event + "@" + supplied;
        if (!gate.inspect().equals(start)) {
            failures++;
            System.out.println("SETUP " + name + " reached " + gate.inspect());
            return;
        }
        var expected = start;
        var reply = LabelGate.Reply.REJECTED;
        if (!cell.equals("-")) {
            expected = cell.equals("9/QUEUED")
                    ? new LabelGate.Snapshot(9, LabelGate.Phase.QUEUED)
                    : new LabelGate.Snapshot(revision, LabelGate.Phase.valueOf(cell));
            reply = cell.equals("HELD") ? LabelGate.Reply.REVIEW : LabelGate.Reply.ACCEPTED;
        }
        var actual = gate.apply(event, supplied);
        if (actual != reply || !expected.equals(gate.inspect())) {
            failures++;
            System.out.println("FAIL " + name + " expected " + reply + " " + expected
                    + ", saw " + actual + " " + gate.inspect());
        }
    }

    public static void main(String[] args) throws Exception {
        List<String> lines = Files.readAllLines(Path.of(args[0]));
        var events = LabelGate.Event.values();
        String header = "| Revision | Phase | " + String.join(" | ",
                Arrays.stream(events).map(Enum::name).toList()) + " |";
        if (lines.size() != 13 || !lines.get(0).equals(header)
                || !lines.get(1).equals("|" + " :--- |".repeat(8))) {
            throw new IllegalArgumentException("Expected the LBL-04 header and 11 data rows");
        }
        var seen = new HashSet<LabelGate.Snapshot>();
        for (String line : lines.subList(2, lines.size())) {
            String[] c = line.split("\\|", -1);
            if (c.length != 10 || !c[0].isEmpty() || !c[9].isEmpty()) {
                throw new IllegalArgumentException(line);
            }
            int rev = Integer.parseInt(c[1].strip());
            var phase = LabelGate.Phase.valueOf(c[2].strip());
            if ((rev != 8 && rev != 9) || (rev == 9 && phase == LabelGate.Phase.HELD)
                    || !seen.add(new LabelGate.Snapshot(rev, phase))) {
                throw new IllegalArgumentException(line);
            }
            for (int i = 0; i < events.length; i++) {
                check(rev, phase, events[i], rev, c[i + 3].strip());
                check(rev, phase, events[i], rev - 1, "-");
            }
        }
        System.out.printf("Matrix checks = %d, failures = %d%n", checks, failures);
        if (failures > 0) System.exit(1);
    }
}
