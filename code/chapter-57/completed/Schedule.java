import java.util.*;

public final class Schedule {
    public static String run(String input) {
        var prerequisites = Map.of("F", "", "D", "F", "R", "F", "I", "D R");
        var seen = new HashSet<String>();
        for (var id : input.split(" ")) {
            if (!prerequisites.containsKey(id) || seen.contains(id)) return "INVALID";
            for (var need : prerequisites.get(id).split(" "))
                if (!need.isEmpty() && !seen.contains(need)) return "EARLY " + id;
            seen.add(id);
        }
        return seen.size()==4 ? "READY" : "PARTIAL";
    }
}
