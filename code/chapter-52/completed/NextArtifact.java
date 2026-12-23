import java.util.*;

public final class NextArtifact {
    public static String run(String input) {
        var done = new HashSet<>(List.of(input.split(" ")));
        if (!done.contains("proposal")) return "proposal";
        var available = new TreeSet<String>();
        for (var name : List.of("design", "specs")) {
            if (!done.contains(name)) available.add(name);
        }
        if (!available.isEmpty()) return String.join(",", available);
        if (!done.contains("evidence")) return "evidence";
        return done.contains("tasks") ? "APPLY" : "tasks";
    }
}
