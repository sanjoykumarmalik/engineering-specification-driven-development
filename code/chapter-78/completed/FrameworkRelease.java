import java.util.*;

public final class FrameworkRelease {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "DEV";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "DEV/package" -> "SEALED";
                case "SEALED/verify" -> "TESTED";
                case "TESTED/unsafe" -> "HOLD";
                case "TESTED/pilot" -> "CANARY";
                case "CANARY/regression" -> "ROLLBACK";
                case "ROLLBACK/restore" -> "RESTORED";
                case "CANARY/accept" -> "RELEASED";
                case "RELEASED/retire" -> "RETIRED";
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
