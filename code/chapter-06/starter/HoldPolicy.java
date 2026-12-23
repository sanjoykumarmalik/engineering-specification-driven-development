import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Evaluate one authoritative snapshot. No clock reads, writes or notifications. */
public final class HoldPolicy {
    private HoldPolicy() {}
    public enum Action { WAIT, REQUEST, RECORDED, CLOSED }
    public record Decision(Instant due, Action action) {}

    public static Decision evaluate(Instant opened, Instant observed,
                                    Optional<Instant> resolved, boolean recorded) {
        Objects.requireNonNull(opened);
        Objects.requireNonNull(observed);
        Objects.requireNonNull(resolved);
        if (observed.isBefore(opened)) {
            throw new IllegalArgumentException("Observation precedes opening");
        }
        if (resolved.isPresent()) {
            Instant end = resolved.get();
            if (end.isBefore(opened) || end.isAfter(observed)) {
                throw new IllegalArgumentException("Resolution outside snapshot");
            }
        }

        Instant due = opened.plus(Duration.ofMinutes(10));
        if (resolved.isPresent()) return new Decision(due, Action.CLOSED);
        if (recorded) return new Decision(due, Action.RECORDED);
        if (!observed.isAfter(due)) return new Decision(due, Action.WAIT);
        return new Decision(due, Action.REQUEST);
    }
}
