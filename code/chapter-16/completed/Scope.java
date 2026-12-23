import java.util.*;

public final class Scope {
    public static String run(String input) {
        Set<String> approved = Set.of("src/Route.java", "src/Receipt.java");
        var rejected = new TreeSet<String>();
        for (String path : input.split(" ")) {
            if (!approved.contains(path)) rejected.add(path);
        }
        return rejected.isEmpty() ? "IN_SCOPE" : "REVIEW " + String.join(",", rejected);
    }
}
