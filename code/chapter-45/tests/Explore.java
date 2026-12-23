import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = OwnerMessage.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var people = List.of("Meera", "Maya", "Ravi", "Anika");
        for (String owner : people) for (String target : people) {
            if (owner.equals(target)) continue;
            for (int i = 1; i <= 5; i++) {
                String key = "E" + i + "/" + owner + "/" + target + "/";
                expect(key + "pending", "%s still owns E%d. %s has not accepted."
                        .formatted(owner, i, target));
                expect(key + "withdrawn", "HIDDEN");
                expect(key + "accepted", "HIDDEN");
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
