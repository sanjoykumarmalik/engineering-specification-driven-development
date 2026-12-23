import java.util.*;

public final class AuditTrail {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "OPEN";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "OPEN/request" -> "LOGGED";
                case "LOGGED/refuse" -> "DENIED";
                case "LOGGED/permit" -> "ALLOWED";
                case "ALLOWED/dispatch" -> "SENT";
                case "SENT/receipt" -> "APPLIED";
                case "SENT/timeout" -> "UNKNOWN";
                case "UNKNOWN/lookup" -> "APPLIED";
                case "APPLIED/close" -> "SETTLED";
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
