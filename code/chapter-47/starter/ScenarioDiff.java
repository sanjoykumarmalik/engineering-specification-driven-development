import java.util.*;

public final class ScenarioDiff {
    static Set<String> ids(String raw) {
        var result = new TreeSet<String>();
        if (!raw.equals("-")) result.addAll(List.of(raw.split(",")));
        return result;
    }
    public static String run(String input) {
        var p = input.split(" ");
        var old = ids(p[0]);
        var next = ids(p[1]);
        var retired = ids(p[2]);
        if (!old.containsAll(retired) || !Collections.disjoint(next, retired))
            return "RETIREMENT_ERROR";
        old.removeAll(retired);
        if (next.size() >= old.size()) return "COVERED";
        old.removeAll(next);
        return old.isEmpty() ? "COVERED" : "LOST " + String.join(",", old);
    }
}
