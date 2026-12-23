import java.util.*;

public final class ContextRelease {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "RAW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "RAW/inventory" -> "LISTED";
                case "LISTED/restricted" -> "LOCAL";
                case "LISTED/synthesize" -> "DRAFT";
                case "DRAFT/inspect" -> "CLEARED";
                case "CLEARED/append" -> "CLEARED";
                case "DIRTY/rebuild" -> "DRAFT";
                case "CLEARED/release" -> "SENT";
                case "SENT/review" -> "FINISHED";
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
