import java.time.Instant;
import java.util.*;

public final class Expiry {
    static final Instant DEADLINE = Instant.parse("2026-12-23T15:15:00Z");
    enum State { PENDING_PAYMENT, PAID, CANCELLED }
    enum Step { EARLY_PAY, EARLY_SCAN, LATE_PAY, DUE_SCAN, ABORT }
    record Snapshot(State state, int available, int cancellations) {}
    record Decision(Snapshot after, String outcome) {}
    static final Snapshot START = new Snapshot(State.PENDING_PAYMENT, 3, 0);

    static Decision decide(Snapshot before, Instant deadline, Instant now,
                           boolean payment, boolean abort) {
        if (deadline == null) return new Decision(before, "REVIEW");
        if (before.state() != State.PENDING_PAYMENT) {
            return new Decision(before, payment ? "RECONCILE" : "NOOP");
        }
        boolean due = !now.isBefore(deadline);
        if (payment) {
            if (due) return new Decision(before, "RECONCILE");
            return new Decision(new Snapshot(State.PAID, before.available(), before.cancellations()), "ACCEPT");
        }
        if (!due) return new Decision(before, "WAIT");
        Snapshot pendingWrite = new Snapshot(State.CANCELLED, before.available() + 2, before.cancellations() + 1);
        if (abort) return new Decision(before, "ROLLBACK");
        return new Decision(pendingWrite, "RELEASE");
    }

    static Decision apply(Snapshot before, Step step) {
        Instant now = switch (step) {
            case EARLY_PAY, EARLY_SCAN -> DEADLINE.minusNanos(1000);
            case LATE_PAY, DUE_SCAN, ABORT -> DEADLINE;
        };
        return decide(before, DEADLINE, now,
                step == Step.EARLY_PAY || step == Step.LATE_PAY, step == Step.ABORT);
    }

    static void check(boolean ok, Object context) {
        if (!ok) throw new AssertionError(context);
    }

    static int explore(List<Step> history, boolean due, Snapshot current) {
        if (history.size() == 4) return 1;
        int leaves = 0;
        for (Step step : Step.values()) {
            boolean early = step == Step.EARLY_PAY || step == Step.EARLY_SCAN;
            if (early && due) continue;
            List<Step> next = new ArrayList<>(history);
            next.add(step);
            Decision d = apply(current, step);
            boolean paid = next.contains(Step.EARLY_PAY);
            boolean released = !paid && next.contains(Step.DUE_SCAN);
            Snapshot expected = paid ? new Snapshot(State.PAID, 3, 0)
                    : released ? new Snapshot(State.CANCELLED, 5, 1) : START;
            check(expected.equals(d.after()), next);
            leaves += explore(next, !early, d.after());
        }
        return leaves;
    }

    public static void main(String[] args) {
        check(decide(START, null, DEADLINE, false, false).equals(new Decision(START, "REVIEW")), "legacy");
        check(apply(START, Step.LATE_PAY).equals(new Decision(START, "RECONCILE")), "late payment");
        check(apply(START, Step.EARLY_SCAN).equals(new Decision(START, "WAIT")), "early");
        check(apply(START, Step.ABORT).equals(new Decision(START, "ROLLBACK")), "abort");
        check(decide(START, DEADLINE, DEADLINE.plusSeconds(60), false, false)
                .equals(new Decision(new Snapshot(State.CANCELLED, 5, 1), "RELEASE")), "late scan");
        int count = explore(List.of(), false, START);
        check(count == 211, "schedule count " + count);
        System.out.println("PASS five explicit decisions and " + count + " four-step schedules");
    }
}
