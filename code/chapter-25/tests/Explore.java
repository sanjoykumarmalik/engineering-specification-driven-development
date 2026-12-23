import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Handover.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String recipient : List.of("R", "A")) {
            String other = recipient.equals("R") ? "A" : "R";
            for (int attempts = 1; attempts <= 10; attempts++) {
                String history = "offer/M/3/" + recipient
                        + (" accept/" + other + "/4").repeat(attempts)
                        + " accept/" + recipient + "/4";
                expect(history, "OFFERED" + ",DENIED".repeat(attempts)
                        + ",ACCEPTED owner=" + recipient + " pending=- v5");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
