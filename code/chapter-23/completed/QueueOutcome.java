import java.util.*;

public final class QueueOutcome {
    public static String run(String input) {
        var groups = input.split("/", -1);
        Set<String> eligible = ids(groups[0]);
        Set<String> shown = ids(groups[1]);
        Set<String> owned = ids(groups[2]);
        if (!eligible.containsAll(shown)) return "EXPOSURE";
        if (!shown.equals(eligible)) return "MISSING";
        if (eligible.isEmpty()) return "NO_WORK";
        if (!owned.containsAll(eligible)) return "UNASSIGNED";
        return "COVERED";
    }
    private static Set<String> ids(String group) {
        if (group.equals("-")) return Set.of();
        return new HashSet<>(List.of(group.split(",")));
    }
}
