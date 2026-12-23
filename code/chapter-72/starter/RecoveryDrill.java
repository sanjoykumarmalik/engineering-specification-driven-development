import java.util.*;

public final class RecoveryDrill {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "NEW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "NEW/persist" -> "SAVED";
                case "SAVED/claim" -> "OWNED";
                case "OWNED/dispatch" -> "INFLIGHT";
                case "INFLIGHT/ack" -> "DONE";
                case "INFLIGHT/lost" -> "UNCERTAIN";
                case "UNCERTAIN/present" -> "DONE";
                case "UNCERTAIN/unavailable" -> "UNCERTAIN";
                case "UNCERTAIN/retry" -> "SAVED";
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
