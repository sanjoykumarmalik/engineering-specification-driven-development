import java.util.*;

public final class TrialSet {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "EMPTY";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "EMPTY/pass" -> "PERFECT";
                case "EMPTY/fail" -> "NONE";
                case "PERFECT/pass" -> "PERFECT";
                case "NONE/fail" -> "NONE";
                case "PERFECT/fail" -> "MIXED";
                case "NONE/pass" -> "MIXED";
                case "MIXED/finish" -> "SOMETIMES";
                case "PERFECT/finish" -> "ALWAYS";
                case "NONE/finish" -> "NEVER";
                case "MIXED/pass" -> "MIXED";
                case "MIXED/fail" -> "MIXED";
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
