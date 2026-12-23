import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReviewOutcome.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 20; n++) {
            expect("ok/json/APPROVED/" + n, "INCONSISTENT");
            expect("ok/json/REVISE/" + n, "TRIAGE");
            expect("error/json/APPROVED/" + n, "UNAVAILABLE");
            expect("timeout/json/REVISE/" + n, "UNAVAILABLE");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
