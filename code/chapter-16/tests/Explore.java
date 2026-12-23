import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Scope.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String ok : List.of("src/Route.java", "src/Receipt.java")) {
            for (String dir : List.of("test", "other", "archive", "src/generated")) {
                String outside = dir + ok.substring(3);
                expect(ok + " " + outside, "REVIEW " + outside);
                expect(outside + " " + ok, "REVIEW " + outside);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
