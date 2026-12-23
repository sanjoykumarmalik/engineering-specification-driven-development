import java.time.Instant;
import java.util.List;

public record Roster(List<Shift> shifts) {
    public Roster { shifts = List.copyOf(shifts); }

    public record Shift(String lead, Instant start, Instant end) {
        public Shift {
            if (lead.isBlank() || !start.isBefore(end)) throw new IllegalArgumentException("Invalid shift");
        }
        boolean covers(Instant at) {
            return !at.isBefore(start) && at.isBefore(end);
        }
    }

    public List<String> matches(Instant at) {
        return shifts.stream().filter(s -> s.covers(at)).map(Shift::lead).toList();
    }
}
