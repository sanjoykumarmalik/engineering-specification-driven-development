import java.util.*;

public final class ReleaseSignal {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "START";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "START/define" -> "PLANNED";
                case "PLANNED/blind" -> "HOLD";
                case "PLANNED/sample" -> "MEASURED";
                case "MEASURED/exhausted" -> "HOLD";
                case "MEASURED/within" -> "HEALTHY";
                case "HEALTHY/breach" -> "HEALTHY";
                case "MEASURED/breach" -> "STOPPED";
                case "HEALTHY/clear" -> "PILOT";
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
