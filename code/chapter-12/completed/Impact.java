import java.util.*;

public final class Impact {
    public static String run(String input) {
        var parts = input.split(":", -1);
        var edges = parts[1].split(",");
        var affected = new TreeSet<String>();
        affected.add(parts[0]);
        boolean changed;
        do {
            changed = false;
            for (String edge : edges) {
                var p = edge.split(">");
                if (affected.contains(p[0]) && affected.add(p[1])) changed = true;
            }
        } while (changed);
        return String.join(",", affected);
    }
}
