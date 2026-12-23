import java.util.*;

public final class TrialScore {
    public static String run(String input) {
        int tasks = 0, any = 0, all = 0;
        for (String task : input.split(" ")) {
            if (!task.matches("[PFX]{3}")) return "INVALID";
            tasks++;
            if (task.contains("P")) any++;
            if (!task.contains("F")) all++;
        }
        return "any=" + any + "/" + tasks + " all=" + all + "/" + tasks;
    }
}
