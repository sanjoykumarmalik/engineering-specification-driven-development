import java.util.Optional;

public final class PrinterAdapter {
    public enum Device { LEGACY, REPLACEMENT }
    public enum Signal { OK, COMPLETE, OFFLINE }
    public record Notice(String job, int revision, Signal signal) {}

    private final Device device;
    private final String job;
    private final int revision;

    public PrinterAdapter(Device device, String job, int revision) {
        this.device = java.util.Objects.requireNonNull(device);
        this.job = java.util.Objects.requireNonNull(job);
        this.revision = revision;
    }

    // The surrounding integration has authenticated and decoded the notice.
    // An empty result means the gate receives no print confirmation.
    public Optional<LabelGate.Reply> receive(Notice notice, LabelGate gate) {
        if (!job.equals(notice.job()) || notice.revision() != revision) {
            return Optional.empty();
        }
        boolean finished = switch (device) {
            case LEGACY -> notice.signal() == Signal.OK;
            case REPLACEMENT -> notice.signal() == Signal.COMPLETE;
        };
        if (!finished) return Optional.empty();
        return Optional.of(gate.apply(LabelGate.Event.PRINT_OK, revision));
    }
}
