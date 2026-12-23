import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = DecisionKernel.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("allow","INVALID");
        expect("decode","PARSED");
        expect("deny","INVALID");
        expect("invalid","INVALID");
        expect("record","INVALID");
        expect("resolve","INVALID");
        expect("unknown","INVALID");
        expect("unsupported","INVALID");
        expect("validate","INVALID");
        expect("decode allow","INVALID");
        expect("decode decode","INVALID");
        expect("decode deny","INVALID");
        expect("decode invalid","REFUSED");
        expect("decode record","INVALID");
        expect("decode resolve","INVALID");
        expect("decode unknown","INVALID");
        expect("decode unsupported","INVALID");
        expect("decode validate","VALIDATED");
        expect("decode invalid allow","INVALID");
        expect("decode invalid decode","INVALID");
        expect("decode invalid deny","INVALID");
        expect("decode invalid invalid","INVALID");
        expect("decode invalid record","INVALID");
        expect("decode invalid resolve","INVALID");
        expect("decode invalid unknown","INVALID");
        expect("decode invalid unsupported","INVALID");
        expect("decode invalid validate","INVALID");
        expect("decode validate allow","INVALID");
        expect("decode validate decode","INVALID");
        expect("decode validate deny","INVALID");
        expect("decode validate invalid","INVALID");
        expect("decode validate record","INVALID");
        expect("decode validate resolve","BOUND");
        expect("decode validate unknown","INVALID");
        expect("decode validate unsupported","REFUSED");
        expect("decode validate validate","INVALID");
        expect("decode validate resolve allow","ELIGIBLE");
        expect("decode validate resolve decode","INVALID");
        expect("decode validate resolve deny","BLOCKED");
        expect("decode validate resolve invalid","INVALID");
        expect("decode validate resolve record","INVALID");
        expect("decode validate resolve resolve","INVALID");
        expect("decode validate resolve unknown","INVALID");
        expect("decode validate resolve unsupported","INVALID");
        expect("decode validate resolve validate","INVALID");
        expect("decode validate resolve deny allow","INVALID");
        expect("decode validate resolve deny decode","INVALID");
        expect("decode validate resolve deny deny","INVALID");
        expect("decode validate resolve deny invalid","INVALID");
        expect("decode validate resolve deny record","INVALID");
        expect("decode validate resolve deny resolve","INVALID");
        expect("decode validate resolve deny unknown","INVALID");
        expect("decode validate resolve deny unsupported","INVALID");
        expect("decode validate resolve deny validate","INVALID");
        expect("decode validate resolve allow allow","INVALID");
        expect("decode validate resolve allow decode","INVALID");
        expect("decode validate resolve allow deny","INVALID");
        expect("decode validate resolve allow invalid","INVALID");
        expect("decode validate resolve allow record","RECORDED");
        expect("decode validate resolve allow resolve","INVALID");
        expect("decode validate resolve allow unknown","INVALID");
        expect("decode validate resolve allow unsupported","INVALID");
        expect("decode validate resolve allow validate","INVALID");
        expect("decode validate resolve allow record allow","INVALID");
        expect("decode validate resolve allow record decode","INVALID");
        expect("decode validate resolve allow record deny","INVALID");
        expect("decode validate resolve allow record invalid","INVALID");
        expect("decode validate resolve allow record record","INVALID");
        expect("decode validate resolve allow record resolve","INVALID");
        expect("decode validate resolve allow record unknown","INVALID");
        expect("decode validate resolve allow record unsupported","INVALID");
        expect("decode validate resolve allow record validate","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
