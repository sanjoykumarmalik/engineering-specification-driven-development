import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ReleaseSignal.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("blind","INVALID");
        expect("breach","INVALID");
        expect("clear","INVALID");
        expect("define","PLANNED");
        expect("exhausted","INVALID");
        expect("sample","INVALID");
        expect("unknown","INVALID");
        expect("within","INVALID");
        expect("define blind","HOLD");
        expect("define breach","INVALID");
        expect("define clear","INVALID");
        expect("define define","INVALID");
        expect("define exhausted","INVALID");
        expect("define sample","MEASURED");
        expect("define unknown","INVALID");
        expect("define within","INVALID");
        expect("define blind blind","INVALID");
        expect("define blind breach","INVALID");
        expect("define blind clear","INVALID");
        expect("define blind define","INVALID");
        expect("define blind exhausted","INVALID");
        expect("define blind sample","INVALID");
        expect("define blind unknown","INVALID");
        expect("define blind within","INVALID");
        expect("define sample blind","INVALID");
        expect("define sample breach","STOPPED");
        expect("define sample clear","INVALID");
        expect("define sample define","INVALID");
        expect("define sample exhausted","HOLD");
        expect("define sample sample","INVALID");
        expect("define sample unknown","INVALID");
        expect("define sample within","HEALTHY");
        expect("define sample within blind","INVALID");
        expect("define sample within breach","STOPPED");
        expect("define sample within clear","PILOT");
        expect("define sample within define","INVALID");
        expect("define sample within exhausted","INVALID");
        expect("define sample within sample","INVALID");
        expect("define sample within unknown","INVALID");
        expect("define sample within within","INVALID");
        expect("define sample within breach blind","INVALID");
        expect("define sample within breach breach","INVALID");
        expect("define sample within breach clear","INVALID");
        expect("define sample within breach define","INVALID");
        expect("define sample within breach exhausted","INVALID");
        expect("define sample within breach sample","INVALID");
        expect("define sample within breach unknown","INVALID");
        expect("define sample within breach within","INVALID");
        expect("define sample within clear blind","INVALID");
        expect("define sample within clear breach","INVALID");
        expect("define sample within clear clear","INVALID");
        expect("define sample within clear define","INVALID");
        expect("define sample within clear exhausted","INVALID");
        expect("define sample within clear sample","INVALID");
        expect("define sample within clear unknown","INVALID");
        expect("define sample within clear within","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
