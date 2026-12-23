import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ExtensionHost.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("clean","INVALID");
        expect("discover","FOUND");
        expect("finding","INVALID");
        expect("incompatible","INVALID");
        expect("malformed","INVALID");
        expect("negotiate","INVALID");
        expect("start","INVALID");
        expect("timeout","INVALID");
        expect("unknown","INVALID");
        expect("discover clean","INVALID");
        expect("discover discover","INVALID");
        expect("discover finding","INVALID");
        expect("discover incompatible","HELD");
        expect("discover malformed","INVALID");
        expect("discover negotiate","READY");
        expect("discover start","INVALID");
        expect("discover timeout","INVALID");
        expect("discover unknown","INVALID");
        expect("discover incompatible clean","INVALID");
        expect("discover incompatible discover","INVALID");
        expect("discover incompatible finding","INVALID");
        expect("discover incompatible incompatible","INVALID");
        expect("discover incompatible malformed","INVALID");
        expect("discover incompatible negotiate","INVALID");
        expect("discover incompatible start","INVALID");
        expect("discover incompatible timeout","INVALID");
        expect("discover incompatible unknown","INVALID");
        expect("discover negotiate clean","INVALID");
        expect("discover negotiate discover","INVALID");
        expect("discover negotiate finding","INVALID");
        expect("discover negotiate incompatible","INVALID");
        expect("discover negotiate malformed","INVALID");
        expect("discover negotiate negotiate","INVALID");
        expect("discover negotiate start","RUNNING");
        expect("discover negotiate timeout","INVALID");
        expect("discover negotiate unknown","INVALID");
        expect("discover negotiate start clean","REVIEW");
        expect("discover negotiate start discover","INVALID");
        expect("discover negotiate start finding","BLOCKED");
        expect("discover negotiate start incompatible","INVALID");
        expect("discover negotiate start malformed","HELD");
        expect("discover negotiate start negotiate","INVALID");
        expect("discover negotiate start start","INVALID");
        expect("discover negotiate start timeout","HELD");
        expect("discover negotiate start unknown","INVALID");
        expect("discover negotiate start finding clean","INVALID");
        expect("discover negotiate start finding discover","INVALID");
        expect("discover negotiate start finding finding","INVALID");
        expect("discover negotiate start finding incompatible","INVALID");
        expect("discover negotiate start finding malformed","INVALID");
        expect("discover negotiate start finding negotiate","INVALID");
        expect("discover negotiate start finding start","INVALID");
        expect("discover negotiate start finding timeout","INVALID");
        expect("discover negotiate start finding unknown","INVALID");
        expect("discover negotiate start clean clean","INVALID");
        expect("discover negotiate start clean discover","INVALID");
        expect("discover negotiate start clean finding","INVALID");
        expect("discover negotiate start clean incompatible","INVALID");
        expect("discover negotiate start clean malformed","INVALID");
        expect("discover negotiate start clean negotiate","INVALID");
        expect("discover negotiate start clean start","INVALID");
        expect("discover negotiate start clean timeout","INVALID");
        expect("discover negotiate start clean unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
