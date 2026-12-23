import java.util.*;

public final class Recovery {
    public static String run(String input) {
        boolean intent = false, done = false;
        int deliveries = 0, attempts = 0;
        Set<String> accepted = new HashSet<>();
        for (String event : input.split(" ")) {
            if (event.equals("SAVE")) intent = true;
            else if (event.equals("CRASH")) continue;
            else if (event.equals("LOST") || event.equals("ACK")) {
                if (!intent || done) continue;
                attempts++;
                String key = "attempt-" + attempts;
                if (accepted.add(key)) deliveries++;
                if (event.equals("ACK")) done = true;
            } else throw new IllegalArgumentException(event);
        }
        String state = done ? "DONE" : intent ? "PENDING" : "EMPTY";
        return state + "/" + attempts + "/" + deliveries;
    }
}
