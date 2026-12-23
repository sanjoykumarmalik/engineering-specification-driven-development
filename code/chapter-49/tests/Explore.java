import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = TaskProof.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int stale = 1; stale <= 32; stale++) {
            var row = new StringJoiner(" ").add("b");
            for (int i = 1; i <= 32; i++) {
                row.add("T" + i + "/done/" + (i == stale ? "a" : "b") + "/pass");
            }
            expect(row.toString(), "OPEN T" + stale);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
