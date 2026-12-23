import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = AuditTrail.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("close","INVALID");
        expect("dispatch","INVALID");
        expect("lookup","INVALID");
        expect("permit","INVALID");
        expect("receipt","INVALID");
        expect("refuse","INVALID");
        expect("request","LOGGED");
        expect("timeout","INVALID");
        expect("unknown","INVALID");
        expect("request close","INVALID");
        expect("request dispatch","INVALID");
        expect("request lookup","INVALID");
        expect("request permit","ALLOWED");
        expect("request receipt","INVALID");
        expect("request refuse","DENIED");
        expect("request request","INVALID");
        expect("request timeout","INVALID");
        expect("request unknown","INVALID");
        expect("request refuse close","INVALID");
        expect("request refuse dispatch","INVALID");
        expect("request refuse lookup","INVALID");
        expect("request refuse permit","INVALID");
        expect("request refuse receipt","INVALID");
        expect("request refuse refuse","INVALID");
        expect("request refuse request","INVALID");
        expect("request refuse timeout","INVALID");
        expect("request refuse unknown","INVALID");
        expect("request permit close","INVALID");
        expect("request permit dispatch","SENT");
        expect("request permit lookup","INVALID");
        expect("request permit permit","INVALID");
        expect("request permit receipt","INVALID");
        expect("request permit refuse","INVALID");
        expect("request permit request","INVALID");
        expect("request permit timeout","INVALID");
        expect("request permit unknown","INVALID");
        expect("request permit dispatch close","INVALID");
        expect("request permit dispatch dispatch","INVALID");
        expect("request permit dispatch lookup","INVALID");
        expect("request permit dispatch permit","INVALID");
        expect("request permit dispatch receipt","APPLIED");
        expect("request permit dispatch refuse","INVALID");
        expect("request permit dispatch request","INVALID");
        expect("request permit dispatch timeout","UNKNOWN");
        expect("request permit dispatch unknown","INVALID");
        expect("request permit dispatch receipt close","SETTLED");
        expect("request permit dispatch receipt dispatch","INVALID");
        expect("request permit dispatch receipt lookup","INVALID");
        expect("request permit dispatch receipt permit","INVALID");
        expect("request permit dispatch receipt receipt","INVALID");
        expect("request permit dispatch receipt refuse","INVALID");
        expect("request permit dispatch receipt request","INVALID");
        expect("request permit dispatch receipt timeout","INVALID");
        expect("request permit dispatch receipt unknown","INVALID");
        expect("request permit dispatch timeout close","INVALID");
        expect("request permit dispatch timeout dispatch","INVALID");
        expect("request permit dispatch timeout lookup","APPLIED");
        expect("request permit dispatch timeout permit","INVALID");
        expect("request permit dispatch timeout receipt","INVALID");
        expect("request permit dispatch timeout refuse","INVALID");
        expect("request permit dispatch timeout request","INVALID");
        expect("request permit dispatch timeout timeout","INVALID");
        expect("request permit dispatch timeout unknown","INVALID");
        expect("request permit dispatch receipt close close","INVALID");
        expect("request permit dispatch receipt close dispatch","INVALID");
        expect("request permit dispatch receipt close lookup","INVALID");
        expect("request permit dispatch receipt close permit","INVALID");
        expect("request permit dispatch receipt close receipt","INVALID");
        expect("request permit dispatch receipt close refuse","INVALID");
        expect("request permit dispatch receipt close request","INVALID");
        expect("request permit dispatch receipt close timeout","INVALID");
        expect("request permit dispatch receipt close unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
