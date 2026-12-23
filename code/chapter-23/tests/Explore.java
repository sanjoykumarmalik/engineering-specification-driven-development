import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = QueueOutcome.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var ids = List.of("A", "B", "C");
        for (String eligible : ids) {
            for (String displayed : ids) {
                String pair = eligible + "/" + displayed + "/";
                if (eligible.equals(displayed)) {
                    expect(pair + eligible, "COVERED");
                    expect(pair + "-", "UNASSIGNED");
                } else {
                    expect(pair + eligible, "EXPOSURE");
                    expect(pair + "-", "EXPOSURE");
                }
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
