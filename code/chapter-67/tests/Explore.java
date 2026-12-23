import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ToolPermit.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("approve","INVALID");
        expect("changed","INVALID");
        expect("execute","INVALID");
        expect("expired","INVALID");
        expect("invalid","REFUSED");
        expect("propose","INVALID");
        expect("read","OBSERVED");
        expect("receipt","INVALID");
        expect("unknown","INVALID");
        expect("invalid approve","INVALID");
        expect("invalid changed","INVALID");
        expect("invalid execute","INVALID");
        expect("invalid expired","INVALID");
        expect("invalid invalid","INVALID");
        expect("invalid propose","INVALID");
        expect("invalid read","INVALID");
        expect("invalid receipt","INVALID");
        expect("invalid unknown","INVALID");
        expect("read approve","INVALID");
        expect("read changed","INVALID");
        expect("read execute","INVALID");
        expect("read expired","INVALID");
        expect("read invalid","INVALID");
        expect("read propose","PREPARED");
        expect("read read","INVALID");
        expect("read receipt","INVALID");
        expect("read unknown","INVALID");
        expect("read propose approve","GRANTED");
        expect("read propose changed","CANCELLED");
        expect("read propose execute","INVALID");
        expect("read propose expired","INVALID");
        expect("read propose invalid","INVALID");
        expect("read propose propose","INVALID");
        expect("read propose read","INVALID");
        expect("read propose receipt","INVALID");
        expect("read propose unknown","INVALID");
        expect("read propose changed approve","INVALID");
        expect("read propose changed changed","INVALID");
        expect("read propose changed execute","INVALID");
        expect("read propose changed expired","INVALID");
        expect("read propose changed invalid","INVALID");
        expect("read propose changed propose","INVALID");
        expect("read propose changed read","INVALID");
        expect("read propose changed receipt","INVALID");
        expect("read propose changed unknown","INVALID");
        expect("read propose approve approve","INVALID");
        expect("read propose approve changed","INVALID");
        expect("read propose approve execute","SENT");
        expect("read propose approve expired","CANCELLED");
        expect("read propose approve invalid","INVALID");
        expect("read propose approve propose","INVALID");
        expect("read propose approve read","INVALID");
        expect("read propose approve receipt","INVALID");
        expect("read propose approve unknown","INVALID");
        expect("read propose approve execute approve","INVALID");
        expect("read propose approve execute changed","INVALID");
        expect("read propose approve execute execute","INVALID");
        expect("read propose approve execute expired","INVALID");
        expect("read propose approve execute invalid","INVALID");
        expect("read propose approve execute propose","INVALID");
        expect("read propose approve execute read","INVALID");
        expect("read propose approve execute receipt","CONFIRMED");
        expect("read propose approve execute unknown","INVALID");
        expect("read propose approve execute receipt approve","INVALID");
        expect("read propose approve execute receipt changed","INVALID");
        expect("read propose approve execute receipt execute","INVALID");
        expect("read propose approve execute receipt expired","INVALID");
        expect("read propose approve execute receipt invalid","INVALID");
        expect("read propose approve execute receipt propose","INVALID");
        expect("read propose approve execute receipt read","INVALID");
        expect("read propose approve execute receipt receipt","INVALID");
        expect("read propose approve execute receipt unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
