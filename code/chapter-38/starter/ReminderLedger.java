import java.util.*;

public final class ReminderLedger {
    record Offer(String site, String episode, String generation) {}
    public static String run(String input) {
        var sent = new HashSet<Offer>();
        var log = new StringJoiner(",");
        for (String token : input.split(" ")) {
            var p = token.split("/");
            var key = new Offer(p[0], p[1], "first");
            log.add(sent.add(key) ? "NEW" : "SEEN");
        }
        return log + " count=" + sent.size();
    }
}
