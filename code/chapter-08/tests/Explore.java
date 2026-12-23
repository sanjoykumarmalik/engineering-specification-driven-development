import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = DeliveryLedger.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String original : List.of("M", "R", "A")) {
            for (String next : List.of("M", "R", "A")) {
                String first = "N/E41/" + original;
                String retry = first + "/lost ";
                String reply = original.equals(next) ? "200#1" : "409";
                expect(retry + "N/E41/" + next + " " + first,
                       "?," + reply + ",200#1 jobs=1");
                expect(retry + "S/E41/" + next + " " + first,
                       "?,201#2,200#1 jobs=2");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
