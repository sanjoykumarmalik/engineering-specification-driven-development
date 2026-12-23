import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = DeliveryInbox.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("collision","INVALID");
        expect("gap","INVALID");
        expect("next","INVALID");
        expect("old","INVALID");
        expect("repaired","INVALID");
        expect("repeat","INVALID");
        expect("seed","CURRENT");
        expect("stale","INVALID");
        expect("unknown","INVALID");
        expect("seed collision","QUARANTINE");
        expect("seed gap","PAUSED");
        expect("seed next","CURRENT");
        expect("seed old","CURRENT");
        expect("seed repaired","INVALID");
        expect("seed repeat","CURRENT");
        expect("seed seed","INVALID");
        expect("seed stale","INVALID");
        expect("seed unknown","INVALID");
        expect("seed gap collision","INVALID");
        expect("seed gap gap","INVALID");
        expect("seed gap next","INVALID");
        expect("seed gap old","INVALID");
        expect("seed gap repaired","CURRENT");
        expect("seed gap repeat","INVALID");
        expect("seed gap seed","INVALID");
        expect("seed gap stale","PAUSED");
        expect("seed gap unknown","INVALID");
        expect("seed collision collision","INVALID");
        expect("seed collision gap","INVALID");
        expect("seed collision next","INVALID");
        expect("seed collision old","INVALID");
        expect("seed collision repaired","INVALID");
        expect("seed collision repeat","INVALID");
        expect("seed collision seed","INVALID");
        expect("seed collision stale","INVALID");
        expect("seed collision unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
