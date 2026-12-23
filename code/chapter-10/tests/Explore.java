import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ServiceWindow.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int size : List.of(19, 20)) {
            for (int miss = 0; miss < size; miss++) {
                var rows = new ArrayList<>(Collections.nCopies(size, "30/0"));
                rows.set(miss, "MISS/0");
                String verdict = size == 19 ? "FAIL 18/19" : "PASS 19/20";
                expect(String.join(" ", rows), verdict + " cents=0.00");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
