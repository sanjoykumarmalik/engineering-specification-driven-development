import java.util.*;

public final class DecisionKernel {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "RAW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "RAW/decode" -> "PARSED";
                case "PARSED/invalid" -> "REFUSED";
                case "PARSED/validate" -> "VALIDATED";
                case "VALIDATED/unsupported" -> "VALIDATED";
                case "VALIDATED/resolve" -> "BOUND";
                case "BOUND/deny" -> "BLOCKED";
                case "BOUND/allow" -> "ELIGIBLE";
                case "ELIGIBLE/record" -> "RECORDED";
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
