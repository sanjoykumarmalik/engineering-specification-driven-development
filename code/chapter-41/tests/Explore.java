import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Selection.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (String path : List.of("ready", "absent", "broken")) {
            for (String setting : List.of("on", "off")) {
                String base = setting + "/";
                for (String mode : List.of("inherit", "enable", "skip")) {
                    expect(base + mode + "/gaps/" + path, "GAP_FLOW");
                }
                expect(base + "skip/normal/" + path, "SKIP");
                expect(base + "enable/normal/" + path,
                       path.equals("ready") ? "REFINE" : "CHECK_SCRIPT");
            }
            expect("off/inherit/normal/" + path, "OFF");
            expect("on/inherit/normal/" + path,
                   path.equals("ready") ? "REFINE" : "CHECK_SCRIPT");
        }
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
