import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Readiness.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String scripts : List.of("", " scripts")) {
            for (String visible : List.of("", " visible")) {
                String state = "core method" + scripts + visible;
                expect(state, "SETUP");
                expect(state + " mixed", "CHECK_SCOPE");
                String next = scripts.isEmpty() ? "REPAIR"
                        : visible.isEmpty() ? "RELOAD" : "PROBE";
                expect(state + " config", next);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
