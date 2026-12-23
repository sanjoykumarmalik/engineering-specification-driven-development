import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ContextPack.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int budget = 1; budget <= 20; budget++) {
            String prefix = budget + ":history/2 code/4 log/5 rule/2";
            expect(prefix, "INCOMPLETE");
            String essentials = "rule,case,code";
            String answer;
            if (budget < 9) answer = "INCOMPLETE";
            else if (budget < 11) answer = essentials;
            else if (budget < 14) answer = essentials + ",history";
            else if (budget < 16) answer = essentials + ",log";
            else answer = essentials + ",log,history";
            expect(prefix + " case/3", answer);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
