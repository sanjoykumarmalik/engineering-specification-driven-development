import java.util.*;

public final class Overlap {
    public static String run(String input) {
        var sides = input.split(" ");
        var left = new TreeSet<>(List.of(sides[0].split(",")));
        left.retainAll(List.of(sides[1].split(",")[0]));
        return left.isEmpty() ? "DISJOINT" : "REVIEW " + String.join(",", left);
    }
}
