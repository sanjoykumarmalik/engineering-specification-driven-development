import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class BoundaryChecks {
    public static void main(String[] args) {
        int checks = 0, failed = 0;
        for (Instant start : List.of(Instant.parse("2030-04-15T17:50:00Z"),
                                     Instant.parse("2030-04-15T23:55:00.500Z"),
                                     Instant.parse("2030-12-31T23:55:00.123456789Z"))) {
            Instant target = start.plusSeconds(600);
            for (int delta = -100; delta <= 100; delta++) {
                Instant now = target.plusNanos(delta);
                for (boolean recorded : List.of(false, true)) {
                    for (boolean closed : List.of(false, true)) {
                        Optional<Instant> end = closed ? Optional.of(now) : Optional.empty();
                        var result = HoldPolicy.evaluate(start, now, end, recorded);
                        String action = closed ? "CLOSED" : recorded ? "RECORDED"
                                : delta < 0 ? "WAIT" : "REQUEST";
                        checks++;
                        if (!result.due().equals(target) || !result.action().name().equals(action)) {
                            failed++;
                            if (failed <= 4) System.out.println("FAIL " + now + " expected "
                                    + action + " due " + target + ", saw " + result);
                        }
                    }
                }
            }
        }
        System.out.printf("Boundary checks = %d, failures = %d%n", checks, failed);
        if (failed > 0) System.exit(1);
    }
}
