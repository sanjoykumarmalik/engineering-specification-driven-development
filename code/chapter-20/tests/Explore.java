import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = TrialScore.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var alphabet = List.of("P", "F", "X");
        var histories = new StringJoiner(" ");
        for (String a : alphabet) for (String b : alphabet) {
            for (String c : alphabet) {
                String trial = a + b + c;
                histories.add(trial);
                long passes = trial.chars().filter(ch -> ch == 'P').count();
                expect(trial, "any=" + (passes > 0 ? 1 : 0)
                        + "/1 all=" + (passes == 3 ? 1 : 0) + "/1");
            }
        }
        expect(histories.toString(), "any=19/27 all=1/27");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
