import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = WitnessCheck.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String a : List.of("A","B","C","D")) for (String b : List.of("A","B","C","D")) {
            String expected = a.equals("A") && b.equals("B") ? "MATCH" : "WRONG R1";
            expect("R1/" + a + "/" + b + " R2/C/D", expected);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
