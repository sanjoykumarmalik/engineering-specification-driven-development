import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = NextArtifact.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var names = List.of("proposal","specs","design");
        for (String a : names) for (String b : names) for (String c : names) {
            if (new HashSet<>(List.of(a,b,c)).size() < 3) continue;
            var state = a + " " + b + " " + c;
            expect(state, "evidence");
            expect(state + " evidence", "tasks");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
