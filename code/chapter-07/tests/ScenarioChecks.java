import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.*;

public final class ScenarioChecks {
    private static final Instant CHANGE = Instant.parse("2030-04-15T18:00:00Z");
    private static Instant at(long seconds) { return CHANGE.plusSeconds(seconds); }

    private static Roster roster(String kind) {
        int start = switch (kind) {
            case "NORMAL" -> 0;
            case "GAP" -> 60;
            case "OVERLAP" -> -60;
            default -> throw new IllegalArgumentException(kind);
        };
        int end = kind.equals("OVERLAP") ? 60 : 0;
        return new Roster(List.of(new Roster.Shift("Meera", at(-3600), at(end)),
                                  new Roster.Shift("Ravi", at(start), at(3600))));
    }

    private static void require(boolean valid, String label) {
        if (!valid) throw new IllegalArgumentException(label);
    }

    private static void components() {
        var normal = roster("NORMAL");
        require(normal.matches(at(-1)).equals(List.of("Meera")), "outgoing");
        require(normal.matches(at(0)).equals(List.of("Ravi")), "incoming");
        require(roster("GAP").matches(at(3)).isEmpty(), "gap");
        require(roster("OVERLAP").matches(at(3)).size() == 2, "overlap");
        require(HoldPolicy.evaluate(at(-605), at(-5), Optional.empty(), false).action()
                == HoldPolicy.Action.REQUEST, "eligibility");
        var inbox = new Inbox();
        inbox.deliver("Meera");
        inbox.deliver("Meera");
        require(inbox.arrivals().equals(List.of("Meera","Meera")), "duplicate visibility");
        System.out.println("Component checks = 6, failures = 0");
    }

    private static Escalation.View play(String kind, String events) {
        var flow = new Escalation(at(-605), roster(kind), new Inbox());
        for (String token : events.split(" +")) {
            String[] pair = token.split("@", -1);
            require(pair.length == 2, token);
            Instant when = at(Long.parseLong(pair[1]));
            switch (pair[0]) {
                case "POLL" -> flow.poll(when);
                case "SEND" -> flow.attempt(when);
                case "CLOSE" -> flow.resolve(when);
                default -> throw new IllegalArgumentException(token);
            }
        }
        return flow.inspect();
    }

    public static void main(String[] args) throws Exception {
        components();
        var lines = Files.readAllLines(Path.of(args[0]));
        require(lines.size() >= 3 && lines.getFirst().equals(
                "| ID | Roster | Events | Open | Requests | Status | Arrivals |")
                && lines.get(1).equals("|" + " :--- |".repeat(7)), "Invalid scenario header");
        var ids = new HashSet<String>();
        int failures = 0;
        for (String row : lines.subList(2, lines.size())) {
            String[] c = row.split("\\|", -1);
            require(c.length == 9 && c[0].isEmpty() && c[8].isEmpty(), row);
            for (int i = 1; i <= 7; i++) {
                c[i] = c[i].strip();
                require(!c[i].isEmpty(), row);
            }
            require(c[1].matches("S[0-9]{2,}") && ids.add(c[1]), "Invalid or duplicate ID " + c[1]);
            require(c[4].equals("yes") || c[4].equals("no"), row);
            List<String> arrivals = c[7].equals("-") ? List.of() : List.of(c[7].split(" +"));
            var expected = new Escalation.View(c[4].equals("yes"), Integer.parseInt(c[5]),
                    Escalation.Status.valueOf(c[6]), arrivals);
            var actual = play(c[2], c[3]);
            if (expected.equals(actual)) System.out.println("PASS " + c[1]);
            else {
                failures++;
                System.out.println("FAIL " + c[1] + " expected " + expected + ", saw " + actual);
            }
        }
        System.out.printf("Scenarios = %d, failures = %d%n", ids.size(), failures);
        if (failures > 0) System.exit(1);
    }
}
