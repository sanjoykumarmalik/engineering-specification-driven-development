import java.util.*;

public final class OracleReview {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "PLAN";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "PLAN/baseline" -> "GREEN";
                case "GREEN/alter" -> "MUTATED";
                case "MUTATED/invalid" -> "EXCLUDED";
                case "MUTATED/detected" -> "KILLED";
                case "MUTATED/undetected" -> "SURVIVED";
                case "SURVIVED/equivalent" -> "EXCLUDED";
                case "SURVIVED/distinct" -> "SURVIVED";
                case "GAP/retest" -> "KILLED";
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
