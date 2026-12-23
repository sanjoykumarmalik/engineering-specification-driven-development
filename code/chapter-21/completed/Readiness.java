import java.util.*;

public final class Readiness {
    public static String run(String input) {
        var state = new HashSet<>(List.of(input.split(" ")));
        if (!state.contains("core")) return "MISSING_CORE";
        if (!state.contains("method")) return "MISSING_METHOD";
        if (state.contains("mixed")) return "CHECK_SCOPE";
        if (!state.contains("config")) return "SETUP";
        if (!state.contains("scripts")) return "REPAIR";
        if (!state.contains("visible")) return "RELOAD";
        return "PROBE";
    }
}
