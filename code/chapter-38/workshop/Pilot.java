import java.util.*;

public final class Pilot {
    record Observation(String site, String episode, String generation, String owner,
                       String status, int opened, int now) {}

    static List<String> simulate(List<Observation> observations) {
        var results = new ArrayList<String>();
        var accepted = new StringJoiner(" ");
        for (var o : observations) {
            String state = ReminderWindow.run(o.status() + "/" + o.opened() + "/" + o.now());
            if (!state.equals("DUE")) {
                results.add(state);
                continue;
            }
            accepted.add(o.site() + "/" + o.episode() + "/" + o.generation());
            String ledger = ReminderLedger.run(accepted.toString());
            String decisions = ledger.split(" ")[0];
            results.add(decisions.endsWith("NEW") ? "SHOW-" + o.owner() : "SEEN");
        }
        return results;
    }

    public static void main(String[] args) {
        var history = List.of(
            new Observation("N", "E41", "1", "M", "pending", 0, 299),
            new Observation("N", "E41", "1", "M", "pending", 0, 300),
            new Observation("N", "E41", "1", "M", "pending", 0, 301),
            new Observation("N", "E41", "1", "M", "withdrawn", 0, 302),
            new Observation("N", "E41", "2", "M", "pending", 303, 603),
            new Observation("N", "E42", "1", "R", "accepted", 303, 603),
            new Observation("S", "E41", "1", "A", "pending", 303, 603));
        var actual = simulate(history);
        var expected = List.of("WAIT", "SHOW-M", "SEEN", "CLOSED", "SHOW-M", "CLOSED", "SHOW-A");
        System.out.println(actual);
        if (!actual.equals(expected)) throw new AssertionError(expected);
    }
}
