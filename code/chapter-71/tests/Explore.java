import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = TrialSet.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("fail","NONE");
        expect("finish","INVALID");
        expect("pass","PERFECT");
        expect("unknown","INVALID");
        expect("pass fail","MIXED");
        expect("pass finish","ALWAYS");
        expect("pass pass","PERFECT");
        expect("pass unknown","INVALID");
        expect("fail fail","NONE");
        expect("fail finish","NEVER");
        expect("fail pass","MIXED");
        expect("fail unknown","INVALID");
        expect("pass fail fail","MIXED");
        expect("pass fail finish","SOMETIMES");
        expect("pass fail pass","MIXED");
        expect("pass fail unknown","INVALID");
        expect("pass fail finish fail","INVALID");
        expect("pass fail finish finish","INVALID");
        expect("pass fail finish pass","INVALID");
        expect("pass fail finish unknown","INVALID");
        expect("pass finish fail","INVALID");
        expect("pass finish finish","INVALID");
        expect("pass finish pass","INVALID");
        expect("pass finish unknown","INVALID");
        expect("fail finish fail","INVALID");
        expect("fail finish finish","INVALID");
        expect("fail finish pass","INVALID");
        expect("fail finish unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
