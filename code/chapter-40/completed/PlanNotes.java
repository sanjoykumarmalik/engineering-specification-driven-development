import java.util.*;

public final class PlanNotes {
    public static String run(String input) {
        var tokens = List.of(input.split(" "));
        if (!tokens.contains("REM-01")) return input;
        int count = Collections.frequency(tokens, "NORTH");
        if (count > 1) return "CONFLICT";
        if (count == 1) return input;
        return input + " NORTH";
    }
}
