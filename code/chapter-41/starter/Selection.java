import java.util.*;

public final class Selection {
    public static String run(String input) {
        var p = input.split("/");
        if (p[2].equals("gaps")) return "GAP_FLOW";
        if (p[1].equals("skip") && p[0].equals("off")) return "SKIP";
        boolean active = p[0].equals("on") || p[1].equals("enable");
        if (!active) return "OFF";
        return p[3].equals("ready") ? "REFINE" : "CHECK_SCRIPT";
    }
}
