import java.util.*;

public final class Gate {
    public static String run(String input) {
        var required = new HashSet<>(List.of("shape","mapping","replay"));
        boolean failed = false;
        for (var entry : input.split(" ")) {
            var p = entry.split("/", -1);
            if (p.length != 2 || !required.remove(p[0])) return "ERROR";
            if (p[1].equals("fail")) failed = true;
            else if (!p[1].equals("pass")) return "ERROR";
        }
        if (!required.isEmpty()) return "ERROR";
        return failed ? "BLOCK" : "REVIEW";
    }
}
