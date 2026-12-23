import java.util.*;

public final class WaveCheck {
    public static String run(String input) {
        var plans = input.split(" ");
        var waves = new HashMap<String,Integer>();
        for (String plan : plans) {
            var p = plan.split("/");
            waves.put(p[0], Integer.parseInt(p[1]));
        }
        var writes = new HashSet<String>();
        for (String plan : plans) {
            var p = plan.split("/");
            int wave = waves.get(p[0]);
            if (!p[3].equals("-") && waves.getOrDefault(p[3], Integer.MAX_VALUE) >= wave)
                return "DEPENDENCY " + p[0];
            if (!writes.add(wave + "/" + p[2])) return "COLLISION " + p[2];
        }
        return "OK";
    }
}
