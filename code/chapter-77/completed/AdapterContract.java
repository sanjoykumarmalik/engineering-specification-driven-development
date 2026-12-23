import java.util.*;

public final class AdapterContract {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "SOURCE";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "SOURCE/identify" -> "KNOWN";
                case "KNOWN/parse" -> "EXTRACTED";
                case "EXTRACTED/ambiguous" -> "REJECTED";
                case "EXTRACTED/map" -> "MAPPED";
                case "MAPPED/loss" -> "REJECTED";
                case "MAPPED/compare" -> "CHECKED";
                case "CHECKED/emit" -> "READY";
                case "READY/upgrade" -> "STALE";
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
