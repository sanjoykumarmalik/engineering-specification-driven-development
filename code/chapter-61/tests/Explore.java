import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ExceptionWindow.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("approve","INVALID");
        expect("begin","INVALID");
        expect("crossTenant","INVALID");
        expect("expiry","INVALID");
        expect("read","INVALID");
        expect("reconcile","INVALID");
        expect("revoke","INVALID");
        expect("submit","REVIEW");
        expect("unknown","INVALID");
        expect("submit approve","ARMED");
        expect("submit begin","INVALID");
        expect("submit crossTenant","REFUSED");
        expect("submit expiry","INVALID");
        expect("submit read","INVALID");
        expect("submit reconcile","INVALID");
        expect("submit revoke","INVALID");
        expect("submit submit","INVALID");
        expect("submit unknown","INVALID");
        expect("submit crossTenant approve","INVALID");
        expect("submit crossTenant begin","INVALID");
        expect("submit crossTenant crossTenant","INVALID");
        expect("submit crossTenant expiry","INVALID");
        expect("submit crossTenant read","INVALID");
        expect("submit crossTenant reconcile","INVALID");
        expect("submit crossTenant revoke","INVALID");
        expect("submit crossTenant submit","INVALID");
        expect("submit crossTenant unknown","INVALID");
        expect("submit approve approve","INVALID");
        expect("submit approve begin","ACTIVE");
        expect("submit approve crossTenant","INVALID");
        expect("submit approve expiry","INVALID");
        expect("submit approve read","INVALID");
        expect("submit approve reconcile","INVALID");
        expect("submit approve revoke","INVALID");
        expect("submit approve submit","INVALID");
        expect("submit approve unknown","INVALID");
        expect("submit approve begin approve","INVALID");
        expect("submit approve begin begin","INVALID");
        expect("submit approve begin crossTenant","INVALID");
        expect("submit approve begin expiry","STOPPED");
        expect("submit approve begin read","ACTIVE");
        expect("submit approve begin reconcile","INVALID");
        expect("submit approve begin revoke","STOPPED");
        expect("submit approve begin submit","INVALID");
        expect("submit approve begin unknown","INVALID");
        expect("submit approve begin revoke approve","INVALID");
        expect("submit approve begin revoke begin","INVALID");
        expect("submit approve begin revoke crossTenant","INVALID");
        expect("submit approve begin revoke expiry","INVALID");
        expect("submit approve begin revoke read","INVALID");
        expect("submit approve begin revoke reconcile","CLOSED");
        expect("submit approve begin revoke revoke","INVALID");
        expect("submit approve begin revoke submit","INVALID");
        expect("submit approve begin revoke unknown","INVALID");
        expect("submit approve begin revoke reconcile approve","INVALID");
        expect("submit approve begin revoke reconcile begin","INVALID");
        expect("submit approve begin revoke reconcile crossTenant","INVALID");
        expect("submit approve begin revoke reconcile expiry","INVALID");
        expect("submit approve begin revoke reconcile read","INVALID");
        expect("submit approve begin revoke reconcile reconcile","INVALID");
        expect("submit approve begin revoke reconcile revoke","INVALID");
        expect("submit approve begin revoke reconcile submit","INVALID");
        expect("submit approve begin revoke reconcile unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
