import java.util.Objects;

/** A decision for one order snapshot. No state changes or external calls. */
public final class CancellationPolicy {
    private CancellationPolicy() {}

    public enum Stage { PLACED, PACKING, DISPATCHED, CANCELLED }
    public enum Decision { ALLOW, TOO_LATE, ALREADY_CANCELLED, NOT_FOUND }

    public record Order(String tenant, Stage stage) {
        public Order {
            Objects.requireNonNull(tenant);
            Objects.requireNonNull(stage);
        }
    }

    public static Decision decide(String callerTenant, Order order) {
        Objects.requireNonNull(callerTenant);
        if (order == null || !callerTenant.equals(order.tenant())) {
            return Decision.NOT_FOUND;
        }

        return switch (order.stage()) {
            case PLACED -> Decision.ALLOW;
            case PACKING, DISPATCHED -> Decision.TOO_LATE;
            case CANCELLED -> Decision.ALREADY_CANCELLED;
        };
    }
}
