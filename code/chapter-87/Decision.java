import java.time.Instant;
import java.util.List;

public final class Decision {
    record Line(String sku, boolean active, int available, int requested,
                Instant deadline, Instant evaluatedAt) {}

    // The calling adapter already validated distinct SKUs and positive quantities.
    // A missing row is represented by active=false.
    static String decide(List<Line> request, boolean proposed) {
        for (Line line : request.stream().sorted(java.util.Comparator.comparing(Line::sku)).toList()) {
            if (!line.active()) return "422:" + line.sku();
            if (proposed && line.deadline() != null && line.evaluatedAt().isBefore(line.deadline())) {
                return "409:STOCK_SUSPENDED:" + line.sku();
            }
            if (line.available() < line.requested()) return "409:SHORT:" + line.sku();
        }
        return "ALLOW";
    }

    record Example(String id, List<Line> lines, String oldValue, String newValue) {}

    public static void main(String[] args) {
        Instant cut = Instant.parse("2026-12-23T15:00:00Z");
        Instant before = cut.minusNanos(1000);
        Line free = new Line("A", true, 1, 1, null, before);
        Line shortA = new Line("A", true, 0, 1, null, before);
        Line holdB = new Line("B", true, 1, 1, cut, before);
        String holdA = "409:STOCK_SUSPENDED:A";
        List<Example> cases = List.of(
            new Example("S1", List.of(free), "ALLOW", "ALLOW"),
            new Example("S2", List.of(new Line("A", false, 0, 1, cut, before)), "422:A", "422:A"),
            new Example("S3", List.of(new Line("B", false, 0, 1, null, before), shortA),
                    "409:SHORT:A", "409:SHORT:A"),
            new Example("S4", List.of(new Line("A", true, 0, 1, cut, before)), "409:SHORT:A", holdA),
            new Example("S5", List.of(new Line("A", true, 1, 1, cut, cut)), "ALLOW", "ALLOW"),
            new Example("S6", List.of(holdB, free), "ALLOW", "409:STOCK_SUSPENDED:B"),
            new Example("S7", List.of(holdB, shortA), "409:SHORT:A", "409:SHORT:A"),
            new Example("S8", List.of(new Line("A", true, 0, 1, cut, cut.plusNanos(1000))),
                    "409:SHORT:A", "409:SHORT:A")
        );
        for (Example c : cases) {
            String old = decide(c.lines(), false);
            String next = decide(c.lines(), true);
            System.out.println(c.id() + " " + old + " -> " + next);
            if (!old.equals(c.oldValue()) || !next.equals(c.newValue())) {
                throw new AssertionError(c.id());
            }
        }
    }
}
