import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Withdraw.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int count = 0; count <= 20; count++) {
            String prefix = "withdraw/A/4 ".repeat(count);
            String replies = "DENIED,".repeat(count);
            expect(prefix + "withdraw/M/4 accept/R/4", replies + "WITHDRAWN,STALE M/-/5");
            expect(prefix + "accept/R/4 withdraw/M/4", replies + "ACCEPTED,STALE R/-/5");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
