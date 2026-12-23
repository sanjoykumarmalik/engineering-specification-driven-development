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
        var good = "blocked,ready,reject";
        var traces = List.of(good,"ready","-");
        for (int i=0;i<3;i++) for (int j=0;j<3;j++)
            expect(good+" "+traces.get(i)+" "+traces.get(j),
                   j > 0 ? "RESTORE" : i > 0 ? "DRIFT" : "REVIEW");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
