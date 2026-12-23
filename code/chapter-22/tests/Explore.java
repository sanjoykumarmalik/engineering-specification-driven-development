import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReviewQueue.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        String local = "N/E41/REVIEW/open";
        for (int id = 30; id < 50; id++) {
            String foreign = "S/E" + id + "/REVIEW/open";
            expect("N:" + local + " " + foreign, "E41");
            expect("N:" + foreign + " " + local, "E41");
            expect("N:" + foreign, "EMPTY");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
