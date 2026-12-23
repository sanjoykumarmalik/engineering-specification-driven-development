import java.util.*;

public final class WorkflowEngine {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "OPEN";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "OPEN/human" -> "HUMAN";
                case "OPEN/tests" -> "TESTED";
                case "HUMAN/tests" -> "BOTH";
                case "TESTED/human" -> "BOTH";
                case "TESTED/tests" -> "TESTED";
                case "BOTH/revise" -> "STALE";
                case "BOTH/claim" -> "CLAIMED";
                case "CLAIMED/finish" -> "COMPLETE";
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
