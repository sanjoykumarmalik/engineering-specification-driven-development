import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = IssueBridge.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("assign","INVALID");
        expect("concurrent","INVALID");
        expect("create","INVALID");
        expect("duplicate","INVALID");
        expect("found","INVALID");
        expect("reserve","RESERVED");
        expect("resolve","INVALID");
        expect("uncertain","INVALID");
        expect("unknown","INVALID");
        expect("reserve assign","INVALID");
        expect("reserve concurrent","INVALID");
        expect("reserve create","LINKED");
        expect("reserve duplicate","INVALID");
        expect("reserve found","INVALID");
        expect("reserve reserve","INVALID");
        expect("reserve resolve","INVALID");
        expect("reserve uncertain","LOOKUP");
        expect("reserve unknown","INVALID");
        expect("reserve create assign","LINKED");
        expect("reserve create concurrent","CONFLICT");
        expect("reserve create create","INVALID");
        expect("reserve create duplicate","DETACHED");
        expect("reserve create found","INVALID");
        expect("reserve create reserve","INVALID");
        expect("reserve create resolve","INVALID");
        expect("reserve create uncertain","INVALID");
        expect("reserve create unknown","INVALID");
        expect("reserve uncertain assign","INVALID");
        expect("reserve uncertain concurrent","INVALID");
        expect("reserve uncertain create","INVALID");
        expect("reserve uncertain duplicate","INVALID");
        expect("reserve uncertain found","LINKED");
        expect("reserve uncertain reserve","INVALID");
        expect("reserve uncertain resolve","INVALID");
        expect("reserve uncertain uncertain","INVALID");
        expect("reserve uncertain unknown","INVALID");
        expect("reserve create concurrent assign","INVALID");
        expect("reserve create concurrent concurrent","INVALID");
        expect("reserve create concurrent create","INVALID");
        expect("reserve create concurrent duplicate","INVALID");
        expect("reserve create concurrent found","INVALID");
        expect("reserve create concurrent reserve","INVALID");
        expect("reserve create concurrent resolve","LINKED");
        expect("reserve create concurrent uncertain","INVALID");
        expect("reserve create concurrent unknown","INVALID");
        expect("reserve create duplicate assign","INVALID");
        expect("reserve create duplicate concurrent","INVALID");
        expect("reserve create duplicate create","INVALID");
        expect("reserve create duplicate duplicate","INVALID");
        expect("reserve create duplicate found","INVALID");
        expect("reserve create duplicate reserve","INVALID");
        expect("reserve create duplicate resolve","INVALID");
        expect("reserve create duplicate uncertain","INVALID");
        expect("reserve create duplicate unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
