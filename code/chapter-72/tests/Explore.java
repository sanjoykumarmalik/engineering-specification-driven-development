import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = RecoveryDrill.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("ack","INVALID");
        expect("claim","INVALID");
        expect("dispatch","INVALID");
        expect("lost","INVALID");
        expect("persist","SAVED");
        expect("present","INVALID");
        expect("retry","INVALID");
        expect("unavailable","INVALID");
        expect("unknown","INVALID");
        expect("persist ack","INVALID");
        expect("persist claim","OWNED");
        expect("persist dispatch","INVALID");
        expect("persist lost","INVALID");
        expect("persist persist","INVALID");
        expect("persist present","INVALID");
        expect("persist retry","INVALID");
        expect("persist unavailable","INVALID");
        expect("persist unknown","INVALID");
        expect("persist claim ack","INVALID");
        expect("persist claim claim","INVALID");
        expect("persist claim dispatch","INFLIGHT");
        expect("persist claim lost","INVALID");
        expect("persist claim persist","INVALID");
        expect("persist claim present","INVALID");
        expect("persist claim retry","INVALID");
        expect("persist claim unavailable","INVALID");
        expect("persist claim unknown","INVALID");
        expect("persist claim dispatch ack","DONE");
        expect("persist claim dispatch claim","INVALID");
        expect("persist claim dispatch dispatch","INVALID");
        expect("persist claim dispatch lost","UNCERTAIN");
        expect("persist claim dispatch persist","INVALID");
        expect("persist claim dispatch present","INVALID");
        expect("persist claim dispatch retry","INVALID");
        expect("persist claim dispatch unavailable","INVALID");
        expect("persist claim dispatch unknown","INVALID");
        expect("persist claim dispatch ack ack","INVALID");
        expect("persist claim dispatch ack claim","INVALID");
        expect("persist claim dispatch ack dispatch","INVALID");
        expect("persist claim dispatch ack lost","INVALID");
        expect("persist claim dispatch ack persist","INVALID");
        expect("persist claim dispatch ack present","INVALID");
        expect("persist claim dispatch ack retry","INVALID");
        expect("persist claim dispatch ack unavailable","INVALID");
        expect("persist claim dispatch ack unknown","INVALID");
        expect("persist claim dispatch lost ack","INVALID");
        expect("persist claim dispatch lost claim","INVALID");
        expect("persist claim dispatch lost dispatch","INVALID");
        expect("persist claim dispatch lost lost","INVALID");
        expect("persist claim dispatch lost persist","INVALID");
        expect("persist claim dispatch lost present","DONE");
        expect("persist claim dispatch lost retry","SAVED");
        expect("persist claim dispatch lost unavailable","HELD");
        expect("persist claim dispatch lost unknown","INVALID");
        expect("persist claim dispatch lost unavailable ack","INVALID");
        expect("persist claim dispatch lost unavailable claim","INVALID");
        expect("persist claim dispatch lost unavailable dispatch","INVALID");
        expect("persist claim dispatch lost unavailable lost","INVALID");
        expect("persist claim dispatch lost unavailable persist","INVALID");
        expect("persist claim dispatch lost unavailable present","INVALID");
        expect("persist claim dispatch lost unavailable retry","INVALID");
        expect("persist claim dispatch lost unavailable unavailable","INVALID");
        expect("persist claim dispatch lost unavailable unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
