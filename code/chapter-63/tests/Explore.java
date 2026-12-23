import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ContextRelease.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("append","INVALID");
        expect("inspect","INVALID");
        expect("inventory","LISTED");
        expect("rebuild","INVALID");
        expect("release","INVALID");
        expect("restricted","INVALID");
        expect("review","INVALID");
        expect("synthesize","INVALID");
        expect("unknown","INVALID");
        expect("inventory append","INVALID");
        expect("inventory inspect","INVALID");
        expect("inventory inventory","INVALID");
        expect("inventory rebuild","INVALID");
        expect("inventory release","INVALID");
        expect("inventory restricted","LOCAL");
        expect("inventory review","INVALID");
        expect("inventory synthesize","DRAFT");
        expect("inventory unknown","INVALID");
        expect("inventory restricted append","INVALID");
        expect("inventory restricted inspect","INVALID");
        expect("inventory restricted inventory","INVALID");
        expect("inventory restricted rebuild","INVALID");
        expect("inventory restricted release","INVALID");
        expect("inventory restricted restricted","INVALID");
        expect("inventory restricted review","INVALID");
        expect("inventory restricted synthesize","INVALID");
        expect("inventory restricted unknown","INVALID");
        expect("inventory synthesize append","INVALID");
        expect("inventory synthesize inspect","CLEARED");
        expect("inventory synthesize inventory","INVALID");
        expect("inventory synthesize rebuild","INVALID");
        expect("inventory synthesize release","INVALID");
        expect("inventory synthesize restricted","INVALID");
        expect("inventory synthesize review","INVALID");
        expect("inventory synthesize synthesize","INVALID");
        expect("inventory synthesize unknown","INVALID");
        expect("inventory synthesize inspect append","DIRTY");
        expect("inventory synthesize inspect inspect","INVALID");
        expect("inventory synthesize inspect inventory","INVALID");
        expect("inventory synthesize inspect rebuild","INVALID");
        expect("inventory synthesize inspect release","SENT");
        expect("inventory synthesize inspect restricted","INVALID");
        expect("inventory synthesize inspect review","INVALID");
        expect("inventory synthesize inspect synthesize","INVALID");
        expect("inventory synthesize inspect unknown","INVALID");
        expect("inventory synthesize inspect append append","INVALID");
        expect("inventory synthesize inspect append inspect","INVALID");
        expect("inventory synthesize inspect append inventory","INVALID");
        expect("inventory synthesize inspect append rebuild","DRAFT");
        expect("inventory synthesize inspect append release","INVALID");
        expect("inventory synthesize inspect append restricted","INVALID");
        expect("inventory synthesize inspect append review","INVALID");
        expect("inventory synthesize inspect append synthesize","INVALID");
        expect("inventory synthesize inspect append unknown","INVALID");
        expect("inventory synthesize inspect release append","INVALID");
        expect("inventory synthesize inspect release inspect","INVALID");
        expect("inventory synthesize inspect release inventory","INVALID");
        expect("inventory synthesize inspect release rebuild","INVALID");
        expect("inventory synthesize inspect release release","INVALID");
        expect("inventory synthesize inspect release restricted","INVALID");
        expect("inventory synthesize inspect release review","FINISHED");
        expect("inventory synthesize inspect release synthesize","INVALID");
        expect("inventory synthesize inspect release unknown","INVALID");
        expect("inventory synthesize inspect release review append","INVALID");
        expect("inventory synthesize inspect release review inspect","INVALID");
        expect("inventory synthesize inspect release review inventory","INVALID");
        expect("inventory synthesize inspect release review rebuild","INVALID");
        expect("inventory synthesize inspect release review release","INVALID");
        expect("inventory synthesize inspect release review restricted","INVALID");
        expect("inventory synthesize inspect release review review","INVALID");
        expect("inventory synthesize inspect release review synthesize","INVALID");
        expect("inventory synthesize inspect release review unknown","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
