import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Gate.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        String[] records = {"shape/pass","mapping/pass","replay/pass"};
        for (int mask = 1; mask < 8; mask++) {
            var rows = new ArrayList<String>();
            for (int i = 0; i < 3; i++) if ((mask & (1 << i)) != 0) rows.add(records[i]);
            expect(String.join(" ",rows),mask == 7 ? "REVIEW" : "ERROR");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
