import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;

public final class ExampleChecks {
    private static Instant time(String value) {
        return Instant.parse("2030-04-15T" + value + "Z");
    }

    public static void main(String[] args) throws Exception {
        var lines = Files.readAllLines(Path.of(args[0]));
        if (lines.size() < 3 || !lines.get(0).equals("| ID | Opened | Observed | Resolved | Recorded | Due | Action |")
                || !lines.get(1).equals("|" + " :--- |".repeat(7))) {
            throw new IllegalArgumentException("Expected HOLD-06 header and examples");
        }
        var ids = new HashSet<String>();
        int failures = 0;
        for (String line : lines.subList(2, lines.size())) {
            String[] c = line.split("\\|", -1);
            if (c.length != 9 || !c[0].isEmpty() || !c[8].isEmpty()) {
                throw new IllegalArgumentException(line);
            }
            for (int i = 1; i <= 7; i++) c[i] = c[i].strip();
            if (!c[1].matches("H[0-9]{2,}") || !ids.add(c[1])) {
                throw new IllegalArgumentException("Invalid or duplicate ID " + c[1]);
            }
            Instant opened = time(c[2]);
            Instant observed = time(c[3]);
            Optional<Instant> resolved = c[4].equals("-") ? Optional.empty() : Optional.of(time(c[4]));
            boolean recorded = switch (c[5]) {
                case "yes" -> true;
                case "no" -> false;
                default -> throw new IllegalArgumentException("Invalid flag " + c[5]);
            };
            boolean invalid = c[7].equals("INVALID");
            if (invalid != c[6].equals("-")) throw new IllegalArgumentException(line);
            var expected = invalid ? null : new HoldPolicy.Decision(time(c[6]), HoldPolicy.Action.valueOf(c[7]));
            HoldPolicy.Decision actual;
            try {
                actual = java.util.Objects.requireNonNull(
                        HoldPolicy.evaluate(opened, observed, resolved, recorded));
            } catch (IllegalArgumentException e) {
                actual = null;
            }
            if (java.util.Objects.equals(expected, actual)) {
                System.out.println("PASS " + c[1]);
            } else {
                failures++;
                System.out.println("FAIL " + c[1] + " expected " + expected + ", saw " + actual);
            }
        }
        System.out.printf("Examples = %d, failures = %d%n", ids.size(), failures);
        if (failures > 0) System.exit(1);
    }
}
