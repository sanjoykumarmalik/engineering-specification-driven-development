import java.util.List;

import static java.util.Objects.requireNonNull;

/** One pre-paid order. Create a new store for each independent scenario. */
public final class OrderStore {
    public enum Action { CANCEL, PACK }
    public enum Result { APPLIED, NOT_FOUND, TOO_LATE, ALREADY_CANCELLED, STALE }
    public enum Intent { CONFIRM_CANCELLATION, REQUEST_REFUND, START_PACKING }
    public record Key(String tenant, long id) {
        public Key { requireNonNull(tenant); }
    }
    public record Snapshot(Key key, long version, CancellationPolicy.Stage stage,
                           List<Intent> pending) {
        public Snapshot {
            requireNonNull(key);
            requireNonNull(stage);
            pending = List.copyOf(pending);
        }
    }

    private Snapshot current;

    public OrderStore(Key key, long version, CancellationPolicy.Stage stage) {
        current = new Snapshot(key, version, stage, List.of());
    }

    // For the lab observer only. Real reads must be tenant scoped.
    public synchronized Snapshot inspect() {
        return current;
    }

    public synchronized Result attempt(Key key, long expectedVersion, Action action) {
        requireNonNull(action);
        if (!current.key().equals(key)) return Result.NOT_FOUND;

        var nextStage = action == Action.CANCEL
                ? CancellationPolicy.Stage.CANCELLED : CancellationPolicy.Stage.PACKING;
        var intents = action == Action.CANCEL
                ? List.of(Intent.CONFIRM_CANCELLATION, Intent.REQUEST_REFUND)
                : List.of(Intent.START_PACKING);

        // The original implementation schedules work as soon as a request arrives.
        var queued = new java.util.ArrayList<>(current.pending());
        queued.addAll(intents);
        current = new Snapshot(key, current.version(), current.stage(), queued);

        var order = new CancellationPolicy.Order(key.tenant(), current.stage());
        var eligibility = CancellationPolicy.decide(key.tenant(), order);
        if (eligibility == CancellationPolicy.Decision.ALREADY_CANCELLED) {
            return Result.ALREADY_CANCELLED;
        }
        if (eligibility != CancellationPolicy.Decision.ALLOW) return Result.TOO_LATE;
        if (current.version() != expectedVersion) return Result.STALE;

        current = new Snapshot(key, Math.incrementExact(current.version()), nextStage, queued);
        return Result.APPLIED;
    }
}
