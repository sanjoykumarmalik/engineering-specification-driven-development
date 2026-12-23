import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = ApprovalChain.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("alias","INVALID");
        expect("claim","INVALID");
        expect("countersign","INVALID");
        expect("edit","INVALID");
        expect("receipt","INVALID");
        expect("resubmit","INVALID");
        expect("submit","QUEUED");
        expect("unknown","INVALID");
        expect("withdraw","INVALID");
        expect("submit alias","CONFLICT");
        expect("submit claim","INVALID");
        expect("submit countersign","APPROVED");
        expect("submit edit","INVALID");
        expect("submit receipt","INVALID");
        expect("submit resubmit","INVALID");
        expect("submit submit","INVALID");
        expect("submit unknown","INVALID");
        expect("submit withdraw","INVALID");
        expect("submit alias alias","INVALID");
        expect("submit alias claim","INVALID");
        expect("submit alias countersign","INVALID");
        expect("submit alias edit","INVALID");
        expect("submit alias receipt","INVALID");
        expect("submit alias resubmit","INVALID");
        expect("submit alias submit","INVALID");
        expect("submit alias unknown","INVALID");
        expect("submit alias withdraw","INVALID");
        expect("submit countersign alias","INVALID");
        expect("submit countersign claim","CLAIMED");
        expect("submit countersign countersign","INVALID");
        expect("submit countersign edit","STALE");
        expect("submit countersign receipt","INVALID");
        expect("submit countersign resubmit","INVALID");
        expect("submit countersign submit","INVALID");
        expect("submit countersign unknown","INVALID");
        expect("submit countersign withdraw","CANCELLED");
        expect("submit countersign edit alias","INVALID");
        expect("submit countersign edit claim","INVALID");
        expect("submit countersign edit countersign","INVALID");
        expect("submit countersign edit edit","INVALID");
        expect("submit countersign edit receipt","INVALID");
        expect("submit countersign edit resubmit","QUEUED");
        expect("submit countersign edit submit","INVALID");
        expect("submit countersign edit unknown","INVALID");
        expect("submit countersign edit withdraw","INVALID");
        expect("submit countersign withdraw alias","INVALID");
        expect("submit countersign withdraw claim","INVALID");
        expect("submit countersign withdraw countersign","INVALID");
        expect("submit countersign withdraw edit","INVALID");
        expect("submit countersign withdraw receipt","INVALID");
        expect("submit countersign withdraw resubmit","INVALID");
        expect("submit countersign withdraw submit","INVALID");
        expect("submit countersign withdraw unknown","INVALID");
        expect("submit countersign withdraw withdraw","INVALID");
        expect("submit countersign claim alias","INVALID");
        expect("submit countersign claim claim","INVALID");
        expect("submit countersign claim countersign","INVALID");
        expect("submit countersign claim edit","INVALID");
        expect("submit countersign claim receipt","RECORDED");
        expect("submit countersign claim resubmit","INVALID");
        expect("submit countersign claim submit","INVALID");
        expect("submit countersign claim unknown","INVALID");
        expect("submit countersign claim withdraw","INVALID");
        expect("submit countersign claim receipt alias","INVALID");
        expect("submit countersign claim receipt claim","INVALID");
        expect("submit countersign claim receipt countersign","INVALID");
        expect("submit countersign claim receipt edit","INVALID");
        expect("submit countersign claim receipt receipt","INVALID");
        expect("submit countersign claim receipt resubmit","INVALID");
        expect("submit countersign claim receipt submit","INVALID");
        expect("submit countersign claim receipt unknown","INVALID");
        expect("submit countersign claim receipt withdraw","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
