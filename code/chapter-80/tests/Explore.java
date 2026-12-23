import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = DeskLaunch.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("accept","INVALID");
        expect("approve","INVALID");
        expect("extend","INVALID");
        expect("launch","INVALID");
        expect("leak","INVALID");
        expect("specify","AGREED");
        expect("stale","INVALID");
        expect("unknown","INVALID");
        expect("verify","INVALID");
        expect("specify accept","INVALID");
        expect("specify approve","INVALID");
        expect("specify extend","CONFIGURED");
        expect("specify launch","INVALID");
        expect("specify leak","INVALID");
        expect("specify specify","INVALID");
        expect("specify stale","INVALID");
        expect("specify unknown","INVALID");
        expect("specify verify","INVALID");
        expect("specify extend accept","INVALID");
        expect("specify extend approve","INVALID");
        expect("specify extend extend","INVALID");
        expect("specify extend launch","INVALID");
        expect("specify extend leak","INVALID");
        expect("specify extend specify","INVALID");
        expect("specify extend stale","INVALID");
        expect("specify extend unknown","INVALID");
        expect("specify extend verify","TESTED");
        expect("specify extend verify accept","INVALID");
        expect("specify extend verify approve","APPROVED");
        expect("specify extend verify extend","INVALID");
        expect("specify extend verify launch","INVALID");
        expect("specify extend verify leak","INVALID");
        expect("specify extend verify specify","INVALID");
        expect("specify extend verify stale","HOLD");
        expect("specify extend verify unknown","INVALID");
        expect("specify extend verify verify","INVALID");
        expect("specify extend verify stale accept","INVALID");
        expect("specify extend verify stale approve","INVALID");
        expect("specify extend verify stale extend","INVALID");
        expect("specify extend verify stale launch","INVALID");
        expect("specify extend verify stale leak","INVALID");
        expect("specify extend verify stale specify","INVALID");
        expect("specify extend verify stale stale","INVALID");
        expect("specify extend verify stale unknown","INVALID");
        expect("specify extend verify stale verify","INVALID");
        expect("specify extend verify approve accept","INVALID");
        expect("specify extend verify approve approve","INVALID");
        expect("specify extend verify approve extend","INVALID");
        expect("specify extend verify approve launch","PILOT");
        expect("specify extend verify approve leak","INVALID");
        expect("specify extend verify approve specify","INVALID");
        expect("specify extend verify approve stale","INVALID");
        expect("specify extend verify approve unknown","INVALID");
        expect("specify extend verify approve verify","INVALID");
        expect("specify extend verify approve launch accept","ACCEPTED");
        expect("specify extend verify approve launch approve","INVALID");
        expect("specify extend verify approve launch extend","INVALID");
        expect("specify extend verify approve launch launch","INVALID");
        expect("specify extend verify approve launch leak","STOPPED");
        expect("specify extend verify approve launch specify","INVALID");
        expect("specify extend verify approve launch stale","INVALID");
        expect("specify extend verify approve launch unknown","INVALID");
        expect("specify extend verify approve launch verify","INVALID");
        expect("specify extend verify approve launch leak accept","INVALID");
        expect("specify extend verify approve launch leak approve","INVALID");
        expect("specify extend verify approve launch leak extend","INVALID");
        expect("specify extend verify approve launch leak launch","INVALID");
        expect("specify extend verify approve launch leak leak","INVALID");
        expect("specify extend verify approve launch leak specify","INVALID");
        expect("specify extend verify approve launch leak stale","INVALID");
        expect("specify extend verify approve launch leak unknown","INVALID");
        expect("specify extend verify approve launch leak verify","INVALID");
        expect("specify extend verify approve launch accept accept","INVALID");
        expect("specify extend verify approve launch accept approve","INVALID");
        expect("specify extend verify approve launch accept extend","INVALID");
        expect("specify extend verify approve launch accept launch","INVALID");
        expect("specify extend verify approve launch accept leak","INVALID");
        expect("specify extend verify approve launch accept specify","INVALID");
        expect("specify extend verify approve launch accept stale","INVALID");
        expect("specify extend verify approve launch accept unknown","INVALID");
        expect("specify extend verify approve launch accept verify","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
