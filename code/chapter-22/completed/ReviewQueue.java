import java.util.*;

public final class ReviewQueue {
    public static String run(String input) {
        var parts = input.split(":");
        var visible = new TreeSet<String>();
        for (String item : parts[1].split(" ")) {
            var row = item.split("/");
            boolean sameSite = row[0].equals(parts[0]);
            if (sameSite && row[2].equals("REVIEW") && row[3].equals("open")) {
                visible.add(row[1]);
            }
        }
        return visible.isEmpty() ? "EMPTY" : String.join(",", visible);
    }
}
