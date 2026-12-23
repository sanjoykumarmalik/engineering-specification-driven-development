import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Projection.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int end = 2; end <= 32; end++) {
            String last = "e" + end + "/" + end + "/CLOSE";
            var events = new StringJoiner(" ").add(last);
            for (int i = 1; i < end; i++) events.add("e" + i + "/" + i + "/OPEN");
            events.add(last).add(last);
            expect(events.toString(), "GAP" + ",APPLY".repeat(end)
                   + ",DUP CLOSE@" + end);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
