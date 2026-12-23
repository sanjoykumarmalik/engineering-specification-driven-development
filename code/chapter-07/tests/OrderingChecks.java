import java.time.Instant;
import java.util.List;

public final class OrderingChecks {
    private static final Instant ZERO = Instant.parse("2030-04-15T18:00:00Z");
    private static Instant at(int offset) { return ZERO.plusSeconds(offset); }

    public static void main(String[] args) {
        int count = 0, failures = 0;
        // Last second of the fixture is well inside the incoming shift.
        for (int poll = -5; poll <= 5; poll++) {
            for (int send = poll; send <= 65; send++) {
                for (int start : new int[]{-60, 0, 60}) {
                    int end = start == -60 ? 60 : 0;
                    var roster = new Roster(List.of(
                            new Roster.Shift("Meera", at(-3600), at(end)),
                            new Roster.Shift("Ravi", at(start), at(3600))));
                    var flow = new Escalation(at(-605), roster, new Inbox());
                    flow.poll(at(poll));
                    flow.attempt(at(send));
                    // Expected destinations come from fixture regions, without calling Roster.
                    String expectedLead;
                    if (start == 0) expectedLead = send < 0 ? "Meera" : "Ravi";
                    else if (send >= 60) expectedLead = "Ravi";
                    else if (start == 60 && send < 0) expectedLead = "Meera";
                    else expectedLead = "";
                    boolean review = expectedLead.isEmpty();
                    var expected = new Escalation.View(true, 1,
                            review ? Escalation.Status.REVIEW : Escalation.Status.DELIVERED,
                            review ? List.of() : List.of(expectedLead));
                    count++;
                    if (!flow.inspect().equals(expected)) {
                        failures++;
                        if (failures <= 3) System.out.printf(
                                "FAIL poll=%d send=%d start=%d expected %s, saw %s%n",
                                poll, send, start, expected, flow.inspect());
                    }
                }
            }
        }
        System.out.printf("Schedules = %d, failures = %d%n", count, failures);
        if (failures > 0) System.exit(1);
    }
}
