import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = AdoptionPilot.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("assess","INVALID");
        expect("baseline","INVALID");
        expect("benefit","INVALID");
        expect("burden","INVALID");
        expect("harm","INVALID");
        expect("interview","NEED");
        expect("support","INVALID");
        expect("trial","INVALID");
        expect("unknown","INVALID");
        expect("interview assess","INVALID");
        expect("interview baseline","MEASURED");
        expect("interview benefit","INVALID");
        expect("interview burden","INVALID");
        expect("interview harm","INVALID");
        expect("interview interview","INVALID");
        expect("interview support","INVALID");
        expect("interview trial","INVALID");
        expect("interview unknown","INVALID");
        expect("interview baseline assess","INVALID");
        expect("interview baseline baseline","INVALID");
        expect("interview baseline benefit","INVALID");
        expect("interview baseline burden","INVALID");
        expect("interview baseline harm","INVALID");
        expect("interview baseline interview","INVALID");
        expect("interview baseline support","INVALID");
        expect("interview baseline trial","RUNNING");
        expect("interview baseline unknown","INVALID");
        expect("interview baseline trial assess","REVIEW");
        expect("interview baseline trial baseline","INVALID");
        expect("interview baseline trial benefit","INVALID");
        expect("interview baseline trial burden","INVALID");
        expect("interview baseline trial harm","STOPPED");
        expect("interview baseline trial interview","INVALID");
        expect("interview baseline trial support","INVALID");
        expect("interview baseline trial trial","INVALID");
        expect("interview baseline trial unknown","INVALID");
        expect("interview baseline trial harm assess","INVALID");
        expect("interview baseline trial harm baseline","INVALID");
        expect("interview baseline trial harm benefit","INVALID");
        expect("interview baseline trial harm burden","INVALID");
        expect("interview baseline trial harm harm","INVALID");
        expect("interview baseline trial harm interview","INVALID");
        expect("interview baseline trial harm support","INVALID");
        expect("interview baseline trial harm trial","INVALID");
        expect("interview baseline trial harm unknown","INVALID");
        expect("interview baseline trial assess assess","INVALID");
        expect("interview baseline trial assess baseline","INVALID");
        expect("interview baseline trial assess benefit","EXPAND");
        expect("interview baseline trial assess burden","REVISE");
        expect("interview baseline trial assess harm","INVALID");
        expect("interview baseline trial assess interview","INVALID");
        expect("interview baseline trial assess support","INVALID");
        expect("interview baseline trial assess trial","INVALID");
        expect("interview baseline trial assess unknown","INVALID");
        expect("interview baseline trial assess burden assess","INVALID");
        expect("interview baseline trial assess burden baseline","INVALID");
        expect("interview baseline trial assess burden benefit","INVALID");
        expect("interview baseline trial assess burden burden","INVALID");
        expect("interview baseline trial assess burden harm","INVALID");
        expect("interview baseline trial assess burden interview","INVALID");
        expect("interview baseline trial assess burden support","INVALID");
        expect("interview baseline trial assess burden trial","INVALID");
        expect("interview baseline trial assess burden unknown","INVALID");
        expect("interview baseline trial assess benefit assess","INVALID");
        expect("interview baseline trial assess benefit baseline","INVALID");
        expect("interview baseline trial assess benefit benefit","INVALID");
        expect("interview baseline trial assess benefit burden","INVALID");
        expect("interview baseline trial assess benefit harm","INVALID");
        expect("interview baseline trial assess benefit interview","INVALID");
        expect("interview baseline trial assess benefit support","OWNED");
        expect("interview baseline trial assess benefit trial","INVALID");
        expect("interview baseline trial assess benefit unknown","INVALID");
        expect("interview baseline trial assess benefit support assess","INVALID");
        expect("interview baseline trial assess benefit support baseline","INVALID");
        expect("interview baseline trial assess benefit support benefit","INVALID");
        expect("interview baseline trial assess benefit support burden","INVALID");
        expect("interview baseline trial assess benefit support harm","INVALID");
        expect("interview baseline trial assess benefit support interview","INVALID");
        expect("interview baseline trial assess benefit support support","INVALID");
        expect("interview baseline trial assess benefit support trial","INVALID");
        expect("interview baseline trial assess benefit support unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
