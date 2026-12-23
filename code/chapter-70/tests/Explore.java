import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = OracleReview.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("alter","INVALID");
        expect("baseline","GREEN");
        expect("detected","INVALID");
        expect("distinct","INVALID");
        expect("equivalent","INVALID");
        expect("invalid","INVALID");
        expect("retest","INVALID");
        expect("undetected","INVALID");
        expect("unknown","INVALID");
        expect("baseline alter","MUTATED");
        expect("baseline baseline","INVALID");
        expect("baseline detected","INVALID");
        expect("baseline distinct","INVALID");
        expect("baseline equivalent","INVALID");
        expect("baseline invalid","INVALID");
        expect("baseline retest","INVALID");
        expect("baseline undetected","INVALID");
        expect("baseline unknown","INVALID");
        expect("baseline alter alter","INVALID");
        expect("baseline alter baseline","INVALID");
        expect("baseline alter detected","KILLED");
        expect("baseline alter distinct","INVALID");
        expect("baseline alter equivalent","INVALID");
        expect("baseline alter invalid","EXCLUDED");
        expect("baseline alter retest","INVALID");
        expect("baseline alter undetected","SURVIVED");
        expect("baseline alter unknown","INVALID");
        expect("baseline alter invalid alter","INVALID");
        expect("baseline alter invalid baseline","INVALID");
        expect("baseline alter invalid detected","INVALID");
        expect("baseline alter invalid distinct","INVALID");
        expect("baseline alter invalid equivalent","INVALID");
        expect("baseline alter invalid invalid","INVALID");
        expect("baseline alter invalid retest","INVALID");
        expect("baseline alter invalid undetected","INVALID");
        expect("baseline alter invalid unknown","INVALID");
        expect("baseline alter detected alter","INVALID");
        expect("baseline alter detected baseline","INVALID");
        expect("baseline alter detected detected","INVALID");
        expect("baseline alter detected distinct","INVALID");
        expect("baseline alter detected equivalent","INVALID");
        expect("baseline alter detected invalid","INVALID");
        expect("baseline alter detected retest","INVALID");
        expect("baseline alter detected undetected","INVALID");
        expect("baseline alter detected unknown","INVALID");
        expect("baseline alter undetected alter","INVALID");
        expect("baseline alter undetected baseline","INVALID");
        expect("baseline alter undetected detected","INVALID");
        expect("baseline alter undetected distinct","GAP");
        expect("baseline alter undetected equivalent","EXCLUDED");
        expect("baseline alter undetected invalid","INVALID");
        expect("baseline alter undetected retest","INVALID");
        expect("baseline alter undetected undetected","INVALID");
        expect("baseline alter undetected unknown","INVALID");
        expect("baseline alter undetected distinct alter","INVALID");
        expect("baseline alter undetected distinct baseline","INVALID");
        expect("baseline alter undetected distinct detected","INVALID");
        expect("baseline alter undetected distinct distinct","INVALID");
        expect("baseline alter undetected distinct equivalent","INVALID");
        expect("baseline alter undetected distinct invalid","INVALID");
        expect("baseline alter undetected distinct retest","KILLED");
        expect("baseline alter undetected distinct undetected","INVALID");
        expect("baseline alter undetected distinct unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
