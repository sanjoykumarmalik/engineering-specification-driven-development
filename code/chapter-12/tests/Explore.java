import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Impact.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var edges = List.of("A>B", "B>C", "C>D", "D>E");
        var nodes = List.of("A", "B", "C", "D", "E");
        for (String a : edges) for (String b : edges) {
            for (String c : edges) for (String d : edges) {
                var order = List.of(a, b, c, d);
                if (new HashSet<>(order).size() != 4) continue;
                for (int i = 0; i < nodes.size(); i++) {
                    expect(nodes.get(i) + ":" + String.join(",", order),
                           String.join(",", nodes.subList(i, nodes.size())));
                }
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
