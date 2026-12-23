import java.util.*;

public final class ToolPermit {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "START";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "START/invalid" -> "REFUSED";
                case "START/read" -> "OBSERVED";
                case "OBSERVED/propose" -> "PREPARED";
                case "PREPARED/changed" -> "CANCELLED";
                case "PREPARED/approve" -> "GRANTED";
                case "GRANTED/expired" -> "CANCELLED";
                case "GRANTED/execute" -> "SENT";
                case "SENT/receipt" -> "CONFIRMED";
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
