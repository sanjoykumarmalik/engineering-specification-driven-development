import java.util.*;

public final class ReviewSet {
    public static String run(String input) {
        String[] p = input.split(" ");
        var required = new TreeSet<>(p[0].equals("quick")
                ? List.of("base") : List.of("edge", "gap"));
        for (int i = 1; i < p.length; i++) required.remove(p[i]);
        return required.isEmpty() ? "READY" : "MISSING " + String.join(",", required);
    }
}
