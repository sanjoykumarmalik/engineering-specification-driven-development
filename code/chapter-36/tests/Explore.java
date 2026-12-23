import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReminderWindow.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int start = 0; start <= 1200; start += 30) {
            expect("pending/" + start + "/" + (start + 299), "WAIT");
            expect("pending/" + start + "/" + (start + 300), "DUE");
            expect("accepted/" + start + "/" + (start + 300), "CLOSED");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
