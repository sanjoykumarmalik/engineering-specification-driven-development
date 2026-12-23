import java.util.*;

public final class ExtensionHost {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "IDLE";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "IDLE/discover" -> "FOUND";
                case "FOUND/incompatible" -> "HELD";
                case "FOUND/negotiate" -> "READY";
                case "READY/start" -> "RUNNING";
                case "RUNNING/timeout" -> "RUNNING";
                case "RUNNING/malformed" -> "HELD";
                case "RUNNING/finding" -> "BLOCKED";
                case "RUNNING/clean" -> "REVIEW";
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
