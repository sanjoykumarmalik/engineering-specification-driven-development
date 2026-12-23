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
        for (int edits = 1; edits <= 20; edits++) {
            String prefix = "TEST APPROVE " + "EDIT ".repeat(edits);
            expect(prefix + "TEST ASK", "BLOCK@" + edits);
            expect(prefix + "APPROVE TEST ASK", "BLOCK@" + edits);
            expect(prefix + "TEST APPROVE ASK", "READY@" + edits);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
