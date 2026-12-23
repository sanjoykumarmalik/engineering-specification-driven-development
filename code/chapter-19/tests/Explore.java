import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ToolPolicy.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var tenants = List.of("North", "South", "West");
        for (String caller : tenants) {
            for (String target : tenants) {
                String pair = caller + "/" + target;
                boolean local = caller.equals(target);
                expect("reviewer/lookup/" + pair, local ? "ALLOW" : "DENY");
                expect("builder/draft/" + pair, local ? "CONFIRM" : "DENY");
                expect("reviewer/draft/" + pair, "DENY");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
