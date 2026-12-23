import java.nio.file.*;
import java.util.*;

public final class Readiness {
    private static final List<String> required = List.of(
        "scope", "owner", "isolation", "refusal", "recovery", "support");

    static String decide(List<String> rows) {
        var seen = new HashSet<String>();
        var failed = new TreeSet<String>();
        var pending = new TreeSet<>(required);
        for (var row : rows) {
            String[] p = row.split("\t", -1);
            if (p.length != 3 || !required.contains(p[0]) || !seen.add(p[0])
                    || p[2].isBlank() || p[2].equals("-")) return "INVALID";
            switch (p[1]) {
                case "pass" -> pending.remove(p[0]);
                case "fail" -> failed.add(p[0]);
                case "open" -> { }
                default -> { return "INVALID"; }
            }
        }
        if (!failed.isEmpty()) return "STOP " + String.join(",", failed);
        if (!pending.isEmpty()) return "HOLD " + String.join(",", pending);
        return "REVIEW";
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Supply one TSV file");
        String result = decide(Files.readAllLines(Path.of(args[0])));
        System.out.println(result);
        if (!result.equals("REVIEW")) System.exit(result.equals("INVALID") ? 2 : 1);
    }
}
