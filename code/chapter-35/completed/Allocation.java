import java.util.*;

public final class Allocation {
    public static String run(String input) {
        String[] words = input.split(" ");
        var needed = new TreeSet<>(List.of(words[0].split(",")));
        var owners = new HashMap<String, String>();
        for (int i = 1; i < words.length; i++) {
            String[] p = words[i].split("/");
            if (!needed.contains(p[0])) return "UNPLANNED " + p[0];
            String prior = owners.put(p[0], p[1]);
            if (prior != null && !prior.equals(p[1])) return "CONFLICT " + p[0];
        }
        needed.removeAll(owners.keySet());
        return needed.isEmpty() ? "COVERED" : "MISSING " + String.join(",", needed);
    }
}
