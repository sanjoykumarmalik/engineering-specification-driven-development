import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ArtifactLineage.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("attest","INVALID");
        expect("baseline","SPECIFIED");
        expect("implement","INVALID");
        expect("mismatch","INVALID");
        expect("observe","INVALID");
        expect("package","INVALID");
        expect("promote","INVALID");
        expect("rebuild","INVALID");
        expect("unknown","INVALID");
        expect("baseline attest","INVALID");
        expect("baseline baseline","INVALID");
        expect("baseline implement","SOURCED");
        expect("baseline mismatch","INVALID");
        expect("baseline observe","INVALID");
        expect("baseline package","INVALID");
        expect("baseline promote","INVALID");
        expect("baseline rebuild","INVALID");
        expect("baseline unknown","INVALID");
        expect("baseline implement attest","INVALID");
        expect("baseline implement baseline","INVALID");
        expect("baseline implement implement","INVALID");
        expect("baseline implement mismatch","INVALID");
        expect("baseline implement observe","INVALID");
        expect("baseline implement package","BUILT");
        expect("baseline implement promote","INVALID");
        expect("baseline implement rebuild","INVALID");
        expect("baseline implement unknown","INVALID");
        expect("baseline implement package attest","VERIFIED");
        expect("baseline implement package baseline","INVALID");
        expect("baseline implement package implement","INVALID");
        expect("baseline implement package mismatch","UNBOUND");
        expect("baseline implement package observe","INVALID");
        expect("baseline implement package package","INVALID");
        expect("baseline implement package promote","INVALID");
        expect("baseline implement package rebuild","INVALID");
        expect("baseline implement package unknown","INVALID");
        expect("baseline implement package mismatch attest","INVALID");
        expect("baseline implement package mismatch baseline","INVALID");
        expect("baseline implement package mismatch implement","INVALID");
        expect("baseline implement package mismatch mismatch","INVALID");
        expect("baseline implement package mismatch observe","INVALID");
        expect("baseline implement package mismatch package","INVALID");
        expect("baseline implement package mismatch promote","INVALID");
        expect("baseline implement package mismatch rebuild","INVALID");
        expect("baseline implement package mismatch unknown","INVALID");
        expect("baseline implement package attest attest","INVALID");
        expect("baseline implement package attest baseline","INVALID");
        expect("baseline implement package attest implement","INVALID");
        expect("baseline implement package attest mismatch","INVALID");
        expect("baseline implement package attest observe","INVALID");
        expect("baseline implement package attest package","INVALID");
        expect("baseline implement package attest promote","DEPLOYED");
        expect("baseline implement package attest rebuild","UNBOUND");
        expect("baseline implement package attest unknown","INVALID");
        expect("baseline implement package attest promote attest","INVALID");
        expect("baseline implement package attest promote baseline","INVALID");
        expect("baseline implement package attest promote implement","INVALID");
        expect("baseline implement package attest promote mismatch","INVALID");
        expect("baseline implement package attest promote observe","CONFIRMED");
        expect("baseline implement package attest promote package","INVALID");
        expect("baseline implement package attest promote promote","INVALID");
        expect("baseline implement package attest promote rebuild","INVALID");
        expect("baseline implement package attest promote unknown","INVALID");
        expect("baseline implement package attest promote observe attest","INVALID");
        expect("baseline implement package attest promote observe baseline","INVALID");
        expect("baseline implement package attest promote observe implement","INVALID");
        expect("baseline implement package attest promote observe mismatch","INVALID");
        expect("baseline implement package attest promote observe observe","INVALID");
        expect("baseline implement package attest promote observe package","INVALID");
        expect("baseline implement package attest promote observe promote","INVALID");
        expect("baseline implement package attest promote observe rebuild","INVALID");
        expect("baseline implement package attest promote observe unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
