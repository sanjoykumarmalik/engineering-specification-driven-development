import java.util.ArrayList;
import java.util.List;

/** One authorized order. Calls are sequential and no pending work has been delivered. */
public final class AddressOrder {
    public enum Action { MOVE_A, MOVE_B, MOVE_C, PACK, CANCEL }
    public enum Reply { APPLIED, STALE, TOO_LATE, ALREADY_CANCELLED, UNCHANGED }
    public enum Stage { PLACED, PACKING, CANCELLED }
    public enum Address { A, B, C }
    public enum Job {
        RECEIPT, LABEL_A, LABEL_B, LABEL_C, START_PACKING, CONFIRM, REFUND;

        boolean isLabel() {
            return this == LABEL_A || this == LABEL_B || this == LABEL_C;
        }
    }

    public record State(Stage stage, Address address, int version, List<Job> pending) {
        public State { pending = List.copyOf(pending); }
    }

    private State state = new State(Stage.PLACED, Address.A, 7, List.of(Job.RECEIPT));

    public State inspect() { return state; }

    public Reply apply(Action action, int expectedVersion) {
        if (state.stage() == Stage.CANCELLED) return Reply.ALREADY_CANCELLED;
        if (state.stage() == Stage.PACKING) return Reply.TOO_LATE;
        if (expectedVersion != state.version()) return Reply.STALE;

        var stage = state.stage();
        var address = state.address();
        var pending = new ArrayList<>(state.pending());
        switch (action) {
            case CANCEL -> {
                stage = Stage.CANCELLED;
                pending.removeIf(Job::isLabel);
                pending.add(Job.CONFIRM);
                pending.add(Job.REFUND);
            }
            case PACK -> {
                stage = Stage.PACKING;
                pending.add(Job.START_PACKING);
            }
            case MOVE_A, MOVE_B, MOVE_C -> {
                Address target = switch (action) {
                    case MOVE_A -> Address.A;
                    case MOVE_B -> Address.B;
                    case MOVE_C -> Address.C;
                    default -> throw new IllegalStateException("Expected a move");
                };
                if (target == address) return Reply.UNCHANGED;
                address = target;
                pending.removeIf(Job::isLabel);
                pending.add(switch (target) {
                    case A -> Job.LABEL_A;
                    case B -> Job.LABEL_B;
                    case C -> Job.LABEL_C;
                });
            }
        }
        state = new State(stage, address, Math.incrementExact(state.version()), pending);
        return Reply.APPLIED;
    }
}
