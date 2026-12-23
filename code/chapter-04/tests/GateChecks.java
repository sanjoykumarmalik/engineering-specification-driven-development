import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class GateChecks {
    private static int count, failed;

    // Each step asserts the reply AND the complete snapshot before the next step.
    private static void scenario(String id, String... steps) {
        count++;
        var gate = new LabelGate();
        for (String step : steps) {
            String[] f = step.split(" ");
            var reply = gate.apply(LabelGate.Event.valueOf(f[0]), Integer.parseInt(f[1]));
            var s = gate.inspect();
            String actual = reply + " " + s.revision() + " " + s.phase() + " " + s.destination();
            String expected = String.join(" ", f[2], f[3], f[4], f[5]);
            if (!actual.equals(expected)) {
                failed++;
                System.out.println("FAIL " + id + " at " + f[0] + " expected " + expected
                        + ", saw " + actual);
                return;
            }
        }
        System.out.println("PASS " + id);
    }

    private static void race() throws Exception {
        count++;
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int trial = 0; trial < 100; trial++) {
                var gate = new LabelGate();
                var claim = pool.submit(() -> gate.apply(LabelGate.Event.CLAIM, 8));
                var edit = pool.submit(() -> gate.apply(LabelGate.Event.CORRECT, 8));
                String actual = claim.get(5, TimeUnit.SECONDS) + " " + edit.get(5, TimeUnit.SECONDS)
                        + " " + gate.inspect().revision() + " " + gate.inspect().phase();
                if (!List.of("ACCEPTED REVIEW 8 HELD", "REJECTED ACCEPTED 9 QUEUED").contains(actual)) {
                    failed++;
                    System.out.println("FAIL L13 " + actual);
                    return;
                }
            }
        }
        System.out.println("PASS L13");
    }

    public static void main(String[] args) throws Exception {
        String claim = "CLAIM 8 ACCEPTED 8 CLAIMED B";
        String timeout = "TIMEOUT 8 ACCEPTED 8 UNCERTAIN B";
        String printed = "PRINT_OK 8 ACCEPTED 8 PRINTED B";
        String hold = "CORRECT 8 REVIEW 8 HELD B";
        String retire = "RETIRE 8 ACCEPTED 9 QUEUED C";
        String move = "CORRECT 8 ACCEPTED 9 QUEUED C";
        scenario("L01", move, "CLAIM 8 REJECTED 9 QUEUED C");
        scenario("L02", claim, hold, "RELEASE 8 REJECTED 8 HELD B");
        scenario("L03", claim, timeout, "CLAIM 8 REJECTED 8 UNCERTAIN B");
        scenario("L04", claim, timeout, hold, "PRINT_OK 8 REJECTED 8 HELD B");
        scenario("L05", claim, printed, hold, retire, "PRINT_OK 8 REJECTED 9 QUEUED C");
        scenario("L06", claim, printed, "RELEASE 8 ACCEPTED 8 RELEASED B",
                 "CORRECT 8 REJECTED 8 RELEASED B");
        scenario("L07", claim, timeout, printed, "RELEASE 8 ACCEPTED 8 RELEASED B");
        scenario("L08", claim, hold, "RETIRE 7 REJECTED 8 HELD B", retire,
                 "RETIRE 8 REJECTED 9 QUEUED C");
        scenario("L09", move, "CLAIM 9 ACCEPTED 9 CLAIMED C", "PRINT_OK 9 ACCEPTED 9 PRINTED C",
                 "RELEASE 8 REJECTED 9 PRINTED C", "RELEASE 9 ACCEPTED 9 RELEASED C");
        scenario("L10", claim, "CLAIM 8 REJECTED 8 CLAIMED B", "RELEASE 8 REJECTED 8 CLAIMED B");
        scenario("L11", claim, timeout, "RELEASE 8 REJECTED 8 UNCERTAIN B", hold, retire);
        scenario("L12", "RETIRE 8 REJECTED 8 QUEUED B", "PRINT_OK 8 REJECTED 8 QUEUED B",
                 move, "CORRECT 9 REJECTED 9 QUEUED C");
        race();
        System.out.printf("Scenarios = %d, failures = %d%n", count, failed);
        if (failed > 0) System.exit(1);
    }
}
