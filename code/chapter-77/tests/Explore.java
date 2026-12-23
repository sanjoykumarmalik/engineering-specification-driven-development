import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = AdapterContract.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("ambiguous","INVALID");
        expect("compare","INVALID");
        expect("emit","INVALID");
        expect("identify","KNOWN");
        expect("loss","INVALID");
        expect("map","INVALID");
        expect("parse","INVALID");
        expect("unknown","INVALID");
        expect("upgrade","INVALID");
        expect("identify ambiguous","INVALID");
        expect("identify compare","INVALID");
        expect("identify emit","INVALID");
        expect("identify identify","INVALID");
        expect("identify loss","INVALID");
        expect("identify map","INVALID");
        expect("identify parse","EXTRACTED");
        expect("identify unknown","INVALID");
        expect("identify upgrade","INVALID");
        expect("identify parse ambiguous","REJECTED");
        expect("identify parse compare","INVALID");
        expect("identify parse emit","INVALID");
        expect("identify parse identify","INVALID");
        expect("identify parse loss","INVALID");
        expect("identify parse map","MAPPED");
        expect("identify parse parse","INVALID");
        expect("identify parse unknown","INVALID");
        expect("identify parse upgrade","INVALID");
        expect("identify parse ambiguous ambiguous","INVALID");
        expect("identify parse ambiguous compare","INVALID");
        expect("identify parse ambiguous emit","INVALID");
        expect("identify parse ambiguous identify","INVALID");
        expect("identify parse ambiguous loss","INVALID");
        expect("identify parse ambiguous map","INVALID");
        expect("identify parse ambiguous parse","INVALID");
        expect("identify parse ambiguous unknown","INVALID");
        expect("identify parse ambiguous upgrade","INVALID");
        expect("identify parse map ambiguous","INVALID");
        expect("identify parse map compare","CHECKED");
        expect("identify parse map emit","INVALID");
        expect("identify parse map identify","INVALID");
        expect("identify parse map loss","REJECTED");
        expect("identify parse map map","INVALID");
        expect("identify parse map parse","INVALID");
        expect("identify parse map unknown","INVALID");
        expect("identify parse map upgrade","INVALID");
        expect("identify parse map compare ambiguous","INVALID");
        expect("identify parse map compare compare","INVALID");
        expect("identify parse map compare emit","READY");
        expect("identify parse map compare identify","INVALID");
        expect("identify parse map compare loss","INVALID");
        expect("identify parse map compare map","INVALID");
        expect("identify parse map compare parse","INVALID");
        expect("identify parse map compare unknown","INVALID");
        expect("identify parse map compare upgrade","INVALID");
        expect("identify parse map compare emit ambiguous","INVALID");
        expect("identify parse map compare emit compare","INVALID");
        expect("identify parse map compare emit emit","INVALID");
        expect("identify parse map compare emit identify","INVALID");
        expect("identify parse map compare emit loss","INVALID");
        expect("identify parse map compare emit map","INVALID");
        expect("identify parse map compare emit parse","INVALID");
        expect("identify parse map compare emit unknown","INVALID");
        expect("identify parse map compare emit upgrade","STALE");
        expect("identify parse map compare emit upgrade ambiguous","INVALID");
        expect("identify parse map compare emit upgrade compare","INVALID");
        expect("identify parse map compare emit upgrade emit","INVALID");
        expect("identify parse map compare emit upgrade identify","INVALID");
        expect("identify parse map compare emit upgrade loss","INVALID");
        expect("identify parse map compare emit upgrade map","INVALID");
        expect("identify parse map compare emit upgrade parse","INVALID");
        expect("identify parse map compare emit upgrade unknown","INVALID");
        expect("identify parse map compare emit upgrade upgrade","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
