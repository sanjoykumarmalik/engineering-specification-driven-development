import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ScenarioDiff.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 24; n++) {
            StringJoiner cases = new StringJoiner(",").add("allow");
            for (int i = 1; i <= n; i++) cases.add("new" + i);
            expect("allow,deny " + cases + " -", "LOST deny");
            expect("allow,deny " + cases + ",deny -", "COVERED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
