import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = WorkflowEngine.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("claim","INVALID");
        expect("finish","INVALID");
        expect("human","HUMAN");
        expect("revise","INVALID");
        expect("tests","TESTED");
        expect("unknown","INVALID");
        expect("human claim","INVALID");
        expect("human finish","INVALID");
        expect("human human","INVALID");
        expect("human revise","INVALID");
        expect("human tests","BOTH");
        expect("human unknown","INVALID");
        expect("tests claim","INVALID");
        expect("tests finish","INVALID");
        expect("tests human","BOTH");
        expect("tests revise","INVALID");
        expect("tests tests","TESTED");
        expect("tests unknown","INVALID");
        expect("human tests claim","CLAIMED");
        expect("human tests finish","INVALID");
        expect("human tests human","INVALID");
        expect("human tests revise","STALE");
        expect("human tests tests","INVALID");
        expect("human tests unknown","INVALID");
        expect("human tests revise claim","INVALID");
        expect("human tests revise finish","INVALID");
        expect("human tests revise human","INVALID");
        expect("human tests revise revise","INVALID");
        expect("human tests revise tests","INVALID");
        expect("human tests revise unknown","INVALID");
        expect("human tests claim claim","INVALID");
        expect("human tests claim finish","COMPLETE");
        expect("human tests claim human","INVALID");
        expect("human tests claim revise","INVALID");
        expect("human tests claim tests","INVALID");
        expect("human tests claim unknown","INVALID");
        expect("human tests claim finish claim","INVALID");
        expect("human tests claim finish finish","INVALID");
        expect("human tests claim finish human","INVALID");
        expect("human tests claim finish revise","INVALID");
        expect("human tests claim finish tests","INVALID");
        expect("human tests claim finish unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
