import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = RuleCompiler.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var values = List.of("allow", "deny", "review");
        for (int id = 1; id <= 12; id++) {
            for (String first : values) {
                for (String second : values) {
                    String key = "R" + id + "=";
                    expect(key + first + " R99=deny " + key + second, "DUPLICATE");
                }
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
