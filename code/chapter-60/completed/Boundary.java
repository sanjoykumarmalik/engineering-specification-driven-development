import java.util.*;

public final class Boundary {
    public static String run(String input) {
        var p = input.split("/",-1);
        if (p.length!=8) return "DENY";
        for (var field : p) if (field.isBlank() || field.equals("-")) return "DENY";
        if (!p[2].equals("supervisor") || !p[0].equals(p[3]) ||
            !p[1].equals(p[4])) return "DENY";
        return switch (p[5]) {
            case "accepted", "withdrawn" -> "HIDDEN";
            case "pending" -> p[6].equals(p[7]) ? "SHOW" : "REFRESH";
            default -> "DENY";
        };
    }
}
