import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = Boundary.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        for (var status : List.of("accepted","withdrawn","pending","unknown"))
            for (int a=1;a<=5;a++) for (int b=1;b<=5;b++)
                expect("T/N/supervisor/U/N/"+status+"/"+a+"/"+b,"DENY");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
