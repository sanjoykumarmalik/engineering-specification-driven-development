import java.util.*;

public final class DeliveryInbox {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "EMPTY";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "EMPTY/seed" -> "CURRENT";
                case "CURRENT/repeat" -> "CURRENT";
                case "CURRENT/next" -> "CURRENT";
                case "CURRENT/old" -> "CURRENT";
                case "CURRENT/gap" -> "CURRENT";
                case "PAUSED/stale" -> "PAUSED";
                case "PAUSED/repaired" -> "CURRENT";
                case "CURRENT/collision" -> "QUARANTINE";
                default -> "INVALID";
            };
            if (state.equals("INVALID")) break;
        }
        return state;
    }

    public static void main(String[] args) {
        String result = run(String.join(" ", args));
        System.out.println(result);
        if (result.equals("INVALID")) System.exit(2);
    }
}
