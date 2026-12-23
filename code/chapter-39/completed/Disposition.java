import java.util.*;

public final class Disposition {
    public static String run(String input) {
        var p = input.split("/");
        if (!p[0].equals(p[1])) return "RETEST";
        if (!p[2].equals("pass")) return "REPAIR";
        if (!p[0].equals(p[3])) return "REPLAY";
        if (!p[4].equals("pass")) return "INVESTIGATE";
        return "REVIEW";
    }
}
