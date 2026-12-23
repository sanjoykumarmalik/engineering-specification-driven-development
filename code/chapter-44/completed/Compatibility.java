import java.util.*;

public final class Compatibility {
    public static String run(String input) {
        var tokens = input.split(" ");
        if (!tokens[0].equals("v1")) return "FORMAT";
        var pending = new TreeSet<>(Set.of("read","edit","repeat","restore"));
        var changed = new TreeSet<String>();
        for (int i = 1; i < tokens.length; i++) {
            String[] p = tokens[i].split("/");
            if (!pending.contains(p[0]) || p[2].equals("-")) continue;
            pending.remove(p[0]);
            if (!p[1].equals(p[2])) changed.add(p[0]);
        }
        if (!changed.isEmpty()) return "DRIFT " + String.join(",", changed);
        return pending.isEmpty() ? "COMPATIBLE" : "UNKNOWN " + String.join(",", pending);
    }
}
