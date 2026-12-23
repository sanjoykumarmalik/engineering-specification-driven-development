import java.util.*;

public final class Inventory {
    public static String run(String input) {
        var refresh = new TreeSet<String>();
        for (String item : input.split(" ")) {
            String[] p = item.split("/");
            if (!p[1].equals(p[2])) refresh.add(p[0]);
        }
        return refresh.isEmpty() ? "CURRENT" : "REFRESH " + String.join(",", refresh);
    }
}
