import java.util.*;

public final class Snapshot {
    public static String run(String input) {
        var p = input.split("/");
        if (!p[0].equals(p[1])) return "REJECT";
        if (!p[4].equals("pending")) return "HIDDEN";
        if (p[2].compareTo(p[3]) > 0) return "REFRESH";
        return "SHOW " + p[0] + "/" + p[5] + "@" + p[2];
    }
}
