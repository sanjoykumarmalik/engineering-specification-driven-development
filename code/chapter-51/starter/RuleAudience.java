import java.util.*;

public final class RuleAudience {
    public static String run(String input) {
        var p = input.split("/");
        var labels = List.of(p[1].split(","));
        if (!labels.contains("scope")) return "CONTEXT";
        if (!labels.contains("preserve") && p[0].equals("specs")) return "SPEC_RULE";
        if (labels.contains("replay") != p[0].equals("tasks")) return "TASK_RULE";
        return "OK";
    }
}
