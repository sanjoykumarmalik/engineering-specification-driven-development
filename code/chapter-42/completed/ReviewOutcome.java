import java.util.*;

public final class ReviewOutcome {
    public static String run(String input) {
        var p = input.split("/");
        if (!p[0].equals("ok")) return "UNAVAILABLE";
        if (!p[1].equals("json")) return "MALFORMED";
        int issues = Integer.parseInt(p[3]);
        return switch (p[2]) {
            case "APPROVED" -> issues == 0 ? "NO_FINDING" : "INCONSISTENT";
            case "REVISE" -> issues > 0 ? "TRIAGE" : "INCONSISTENT";
            default -> "UNKNOWN";
        };
    }
}
