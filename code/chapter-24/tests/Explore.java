import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ClaimDesk.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var leads = List.of("M", "R");
        for (String first : leads) for (String next : leads) {
            for (int version = 1; version <= 3; version++) {
                String reply = version == 2 ? "TAKEN" : "STALE";
                expect(first + "@1 " + next + "@" + version,
                       "ACCEPT," + reply + " " + first + "@2");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
