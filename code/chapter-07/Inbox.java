import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Test endpoint. Preserve duplicates so that a test can detect them. */
public final class Inbox {
    private final List<String> arrivals = new ArrayList<>();

    public void deliver(String lead) { arrivals.add(Objects.requireNonNull(lead)); }
    public List<String> arrivals() { return List.copyOf(arrivals); }
}
