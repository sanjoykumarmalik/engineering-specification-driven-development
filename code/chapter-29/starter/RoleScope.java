import java.util.*;

public final class RoleScope {
    public static String run(String input) {
        var required = Set.of("pm", "architect");
        var errors = new TreeSet<>(required);
        for (String value : input.split(" ")) {
            var p = value.split("/");
            int observed = Integer.parseInt(p[1]);
            int wanted = required.contains(p[0]) ? 1 : 0;
            if (observed == wanted) errors.remove(p[0]);
            else if (wanted == 1) errors.add(p[0]);
        }
        return errors.isEmpty() ? "OK" : "CHECK " + String.join(",", errors);
    }
}
