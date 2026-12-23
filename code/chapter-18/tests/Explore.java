import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Handoff.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var builds = List.of("b1", "b2", "b3", "b4");
        for (String candidate : builds) {
            for (String reviewed : builds) {
                String input = String.join("/", "p1", "p1", candidate,
                        candidate, reviewed, "sam", "lee", "pass");
                expect(input, candidate.equals(reviewed) ? "READY" : "REVIEW");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
