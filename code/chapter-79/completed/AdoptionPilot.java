import java.util.*;

public final class AdoptionPilot {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "START";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "START/interview" -> "NEED";
                case "NEED/baseline" -> "MEASURED";
                case "MEASURED/trial" -> "RUNNING";
                case "RUNNING/harm" -> "STOPPED";
                case "RUNNING/assess" -> "REVIEW";
                case "REVIEW/burden" -> "REVISE";
                case "REVIEW/benefit" -> "EXPAND";
                case "EXPAND/support" -> "OWNED";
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
