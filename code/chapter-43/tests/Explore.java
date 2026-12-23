import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = EvidenceJoin.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var suites = List.of("timer", "ledger", "pilot");
        for (String changed : suites) {
            for (int rev = 1; rev <= 12; rev++) {
                String target = "p" + rev;
                var row = new StringJoiner(" ").add("b/" + target);
                for (String suite : suites) {
                    String policy = suite.equals(changed) ? "old" : target;
                    row.add(suite + "/b/" + policy + "/pass");
                }
                expect(row.toString(), "MISSING " + changed);
                expect(row + " " + changed + "/b/" + target + "/pass", "REVIEW");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
