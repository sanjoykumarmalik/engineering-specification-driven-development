import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Disposition.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        var builds = List.of("a","b","c","d");
        for (String current : builds) for (String test : builds) {
            for (String demo : builds) {
                String action = !current.equals(test) ? "RETEST"
                        : current.equals(demo) ? "REVIEW" : "REPLAY";
                expect(current + "/" + test + "/pass/" + demo + "/pass", action);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
