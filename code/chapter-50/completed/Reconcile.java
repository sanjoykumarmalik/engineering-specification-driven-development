import java.util.*;

public final class Reconcile {
    public static String run(String input) {
        var p = input.split(" ");
        if (p[3].equals("other")) return "INVESTIGATE";
        if (p[1].equals(p[2])) {
            return p[3].equals("match") ? "RECORDED" : "CHECK_HISTORY";
        }
        if (p[3].equals("match")) return "INVESTIGATE";
        return p[1].equals(p[0]) ? "ELIGIBLE" : "REBASE";
    }
}
