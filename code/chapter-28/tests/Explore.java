import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = LayerMerge.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (int mask = 0; mask < 32; mask++) {
            var tokens = new StringJoiner(" ");
            var facts = new StringJoiner(",");
            for (int i = 0; i < 5; i++) {
                boolean add = (mask & (1 << i)) != 0;
                tokens.add("s" + i + "/" + (add ? "f" + i : "-"));
                if (add) facts.add("f" + i);
            }
            expect(tokens.toString(), "s4:" + facts);
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
