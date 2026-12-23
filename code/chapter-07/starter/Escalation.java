import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** One tenant, one hold episode, sequential events and a dedicated test inbox. */
public final class Escalation {
    public enum Status { EMPTY, PENDING, DELIVERED, REVIEW, SUPPRESSED }
    public record View(boolean open, int requests, Status status, List<String> arrivals) {}

    private final Instant opened;
    private final Roster roster;
    private final Inbox inbox;
    private Instant last;
    private Instant recordedAt;
    private Instant resolvedAt;
    private int requests;
    private Status status = Status.EMPTY;

    public Escalation(Instant opened, Roster roster, Inbox inbox) {
        this.opened = opened;
        this.last = opened;
        this.roster = roster;
        this.inbox = inbox;
    }

    private void advance(Instant at) {
        if (at.isBefore(last)) throw new IllegalArgumentException("Events out of order");
        last = at;
    }

    public void poll(Instant at) {
        advance(at);
        var decision = HoldPolicy.evaluate(opened, at, Optional.ofNullable(resolvedAt),
                recordedAt != null);
        if (decision.action() == HoldPolicy.Action.REQUEST) {
            recordedAt = at;
            requests++;
            status = Status.PENDING;
        }
    }

    public void resolve(Instant at) {
        advance(at);
        if (resolvedAt == null) resolvedAt = at;
        if (status == Status.PENDING) status = Status.SUPPRESSED;
    }

    public void attempt(Instant at) {
        advance(at);
        if (status != Status.PENDING) return;
        var matches = roster.matches(recordedAt);
        if (matches.size() != 1) {
            status = Status.REVIEW;
            return;
        }
        inbox.deliver(matches.getFirst());
        status = Status.DELIVERED;
    }

    public View inspect() {
        return new View(resolvedAt == null, requests, status, inbox.arrivals());
    }
}
