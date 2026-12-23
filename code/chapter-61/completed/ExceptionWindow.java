import java.util.*;

public final class ExceptionWindow {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "NEW";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "NEW/submit" -> "REVIEW";
                case "REVIEW/crossTenant" -> "REFUSED";
                case "REVIEW/approve" -> "ARMED";
                case "ARMED/begin" -> "ACTIVE";
                case "ACTIVE/read" -> "ACTIVE";
                case "ACTIVE/revoke" -> "STOPPED";
                case "ACTIVE/expiry" -> "STOPPED";
                case "STOPPED/reconcile" -> "CLOSED";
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
