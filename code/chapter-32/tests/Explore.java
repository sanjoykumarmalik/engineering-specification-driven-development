import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = StoryGate.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        String prefix = "";
        for (int i = 1; i <= 25; i++) {
            String clause = "AC" + i;
            expect(prefix + clause + "/C01/-", "GAP " + clause);
            prefix += clause + "/C01/C02 ";
            expect(prefix.strip(), "MAPPED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
