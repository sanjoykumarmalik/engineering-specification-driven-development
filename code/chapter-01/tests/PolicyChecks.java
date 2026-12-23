import static java.lang.System.out;

public final class PolicyChecks {
    private static int checks;
    private static int failures;

    private static void check(String id, CancellationPolicy.Order order,
                              CancellationPolicy.Decision expected) {
        // A distinct String instance also catches accidental reference comparison.
        var actual = CancellationPolicy.decide(new String("north"), order);
        checks++;
        if (actual == expected) {
            out.println("PASS " + id);
        } else {
            failures++;
            out.println("FAIL " + id + " expected " + expected + ", got " + actual);
        }
    }

    public static void main(String[] args) {
        var hidden = CancellationPolicy.Decision.NOT_FOUND;
        check("C01-missing", null, hidden);
        for (var stage : CancellationPolicy.Stage.values()) {
            check("C02-foreign-" + stage, new CancellationPolicy.Order("south", stage), hidden);
        }
        check("C03-placed", new CancellationPolicy.Order("north", CancellationPolicy.Stage.PLACED),
              CancellationPolicy.Decision.ALLOW);
        check("C04-packing", new CancellationPolicy.Order("north", CancellationPolicy.Stage.PACKING),
              CancellationPolicy.Decision.TOO_LATE);
        check("C05-dispatched", new CancellationPolicy.Order("north", CancellationPolicy.Stage.DISPATCHED),
              CancellationPolicy.Decision.TOO_LATE);
        check("C06-cancelled", new CancellationPolicy.Order("north", CancellationPolicy.Stage.CANCELLED),
              CancellationPolicy.Decision.ALREADY_CANCELLED);
        out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures > 0) System.exit(1);
    }
}
