import java.util.*;

public final class EvidenceJoin {
    public static String run(String input) {
        var words = input.split(" ");
        var target = words[0].split("/");
        var required = Set.of("timer", "ledger", "pilot");
        var missing = new TreeSet<>(required);
        var failed = new TreeSet<String>();
        for (int i = 1; i < words.length; i++) {
            var record = words[i].split("/");
            if (!required.contains(record[0])) continue;
            if (!record[1].equals(target[0]) || !record[2].equals(target[1])) continue;
            if (record[3].equals("pass")) missing.remove(record[0]);
            else failed.add(record[0]);
        }
        if (!failed.isEmpty()) return "INVESTIGATE " + String.join(",", failed);
        if (!missing.isEmpty()) return "MISSING " + String.join(",", missing);
        return "REVIEW";
    }
}
