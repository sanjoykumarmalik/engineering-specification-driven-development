import java.util.*;

public final class DeskLaunch {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "IDEA";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "IDEA/specify" -> "AGREED";
                case "AGREED/extend" -> "CONFIGURED";
                case "CONFIGURED/verify" -> "TESTED";
                case "TESTED/stale" -> "HOLD";
                case "TESTED/approve" -> "APPROVED";
                case "APPROVED/launch" -> "PILOT";
                case "PILOT/leak" -> "STOPPED";
                case "PILOT/accept" -> "ACCEPTED";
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
