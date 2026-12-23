import java.util.Objects;

/** One authorized correction from B to C. Model ends at label release. */
public final class LabelGate {
    public enum Phase { QUEUED, CLAIMED, UNCERTAIN, PRINTED, HELD, RELEASED }
    public enum Event { CLAIM, TIMEOUT, PRINT_OK, CORRECT, RETIRE, RELEASE }
    public enum Reply { ACCEPTED, REVIEW, REJECTED }

    public record Snapshot(int revision, Phase phase) {
        public String destination() { return revision == 8 ? "B" : "C"; }
    }

    private Snapshot state = new Snapshot(8, Phase.QUEUED);

    public synchronized Snapshot inspect() {
        return state;
    }

    // The caller has already validated tenant, order, role and evidence.
    public synchronized Reply apply(Event event, int revision) {
        Objects.requireNonNull(event);
        if (revision != state.revision()) return Reply.REJECTED;
        Phase current = state.phase();
        Phase next = switch (event) {
            case CLAIM -> current == Phase.QUEUED ? Phase.CLAIMED : null;
            case TIMEOUT -> current == Phase.CLAIMED ? Phase.UNCERTAIN : null;
            case PRINT_OK -> current == Phase.CLAIMED || current == Phase.UNCERTAIN
                    ? Phase.PRINTED : null;
            case RELEASE -> current == Phase.PRINTED ? Phase.RELEASED : null;
            case CORRECT -> {
                if (revision != 8) yield null;
                yield switch (current) {
                    case QUEUED -> Phase.QUEUED;
                    case CLAIMED, UNCERTAIN, PRINTED -> Phase.HELD;
                    case HELD, RELEASED -> null;
                };
            }
            case RETIRE -> current == Phase.HELD ? Phase.QUEUED : null;
        };
        if (next == null) return Reply.REJECTED;

        boolean replace = event == Event.RETIRE
                || (event == Event.CORRECT && current == Phase.QUEUED);
        state = new Snapshot(replace ? 9 : revision, next);
        return next == Phase.HELD ? Reply.REVIEW : Reply.ACCEPTED;
    }
}
