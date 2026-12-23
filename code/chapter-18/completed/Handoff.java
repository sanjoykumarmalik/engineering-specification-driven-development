import java.util.*;

public final class Handoff {
    public static String run(String input) {
        String[] p = input.split("/");
        String plan = p[0], builtFrom = p[1], candidate = p[2];
        String checked = p[3], reviewed = p[4];
        if (!plan.equals(builtFrom)) return "REPLAN";
        if (!candidate.equals(checked)) return "RETEST";
        if (!candidate.equals(reviewed)) return "REVIEW";
        if (p[5].equals(p[6])) return "SEPARATE";
        return p[7].equals("pass") ? "READY" : "BLOCK";
    }
}
