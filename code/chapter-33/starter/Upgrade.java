import java.util.*;

public final class Upgrade {
    public static String run(String input) {
        String[] sides = input.split(" ");
        var baseline = new TreeSet<>(List.of(sides[0].split(",")));
        var candidate = new TreeSet<>(List.of(sides[1].split(",")));
        var missing = new TreeSet<>(baseline);
        missing.removeAll(candidate);
        if (candidate.size() < baseline.size()) return "BLOCK " + String.join(",", missing);
        candidate.removeAll(baseline);
        return candidate.isEmpty() ? "SAME" : "REVIEW " + String.join(",", candidate);
    }
}
