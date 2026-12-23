import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Compatibility.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var probes = List.of("read","edit","repeat","restore");
        for (String selected : probes) {
            for (int version = 1; version <= 10; version++) {
                var row = new StringJoiner(" ").add("v1");
                for (String probe : probes) {
                    String expected = "r" + version;
                    row.add(probe + "/" + expected + "/" +
                            (probe.equals(selected) ? "different" : expected));
                }
                expect(row.toString(), "DRIFT " + selected);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
