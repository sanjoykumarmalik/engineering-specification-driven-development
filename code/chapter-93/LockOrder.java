import java.util.List;

/** Two writers, two exclusive locks, release on commit. No real database. */
public class LockOrder {
    private static boolean waits(List<String> mine, int acquired,
                                 List<String> other, int held) {
        // A writer that has committed (step 3) holds no locks.
        return acquired < 2 && held < 3
                && other.subList(0, held).contains(mine.get(acquired));
    }

    private static int countStalls(List<String> first, int i, List<String> second, int j,
                                   String history) {
        if (i == 3 && j == 3) return 0;
        boolean left = i < 3 && !waits(first, i, second, j);
        boolean right = j < 3 && !waits(second, j, first, i);
        if (!left && !right) {
            System.out.println("Stalled after" + history);
            return 1;
        }
        int stalls = 0;
        if (left) {
            String step = i < 2 ? first.get(i) : "commit";
            stalls += countStalls(first, i + 1, second, j, history + " X:" + step);
        }
        if (right) {
            String step = j < 2 ? second.get(j) : "commit";
            stalls += countStalls(first, i, second, j + 1, history + " Y:" + step);
        }
        return stalls;
    }

    public static void main(String[] args) {
        var ascending = List.of("A", "B");
        var descending = List.of("B", "A");
        int cases = 0;
        for (var x : List.of(ascending, descending)) {
            for (var y : List.of(ascending, descending)) {
                int caller = countStalls(x, 0, y, 0, "");
                int ordered = countStalls(x.stream().sorted().toList(), 0,
                        y.stream().sorted().toList(), 0, "");
                if (caller != (x.equals(y) ? 0 : 2) || ordered != 0)
                    throw new AssertionError("Unexpected schedule for " + x + " and " + y);
                System.out.printf("X=%s Y=%s caller=%d sorted=%d%n", x, y, caller, ordered);
                cases++;
            }
        }
        System.out.println("PASS " + cases + " request pairs");
    }
}
