import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = PolicyLayers.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("base","BASED");
        expect("drift","INVALID");
        expect("freeze","INVALID");
        expect("merge","INVALID");
        expect("strengthen","INVALID");
        expect("unknown","INVALID");
        expect("weaken","INVALID");
        expect("base base","INVALID");
        expect("base drift","INVALID");
        expect("base freeze","INVALID");
        expect("base merge","COMPOSED");
        expect("base strengthen","INVALID");
        expect("base unknown","CONFLICT");
        expect("base weaken","INVALID");
        expect("base unknown base","INVALID");
        expect("base unknown drift","INVALID");
        expect("base unknown freeze","INVALID");
        expect("base unknown merge","INVALID");
        expect("base unknown strengthen","INVALID");
        expect("base unknown unknown","INVALID");
        expect("base unknown weaken","INVALID");
        expect("base merge base","INVALID");
        expect("base merge drift","INVALID");
        expect("base merge freeze","FROZEN");
        expect("base merge merge","INVALID");
        expect("base merge strengthen","STRICT");
        expect("base merge unknown","INVALID");
        expect("base merge weaken","CONFLICT");
        expect("base merge strengthen base","INVALID");
        expect("base merge strengthen drift","INVALID");
        expect("base merge strengthen freeze","FROZEN");
        expect("base merge strengthen merge","INVALID");
        expect("base merge strengthen strengthen","INVALID");
        expect("base merge strengthen unknown","INVALID");
        expect("base merge strengthen weaken","INVALID");
        expect("base merge strengthen freeze base","INVALID");
        expect("base merge strengthen freeze drift","STALE");
        expect("base merge strengthen freeze freeze","INVALID");
        expect("base merge strengthen freeze merge","INVALID");
        expect("base merge strengthen freeze strengthen","INVALID");
        expect("base merge strengthen freeze unknown","INVALID");
        expect("base merge strengthen freeze weaken","INVALID");
        expect("base merge strengthen freeze drift base","INVALID");
        expect("base merge strengthen freeze drift drift","INVALID");
        expect("base merge strengthen freeze drift freeze","INVALID");
        expect("base merge strengthen freeze drift merge","INVALID");
        expect("base merge strengthen freeze drift strengthen","INVALID");
        expect("base merge strengthen freeze drift unknown","INVALID");
        expect("base merge strengthen freeze drift weaken","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
