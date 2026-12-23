import java.util.*;

public final class EpicEvidence {
    record Finding(int revision, String result) {}
    public static String run(String input) {
        var tokens = input.split(" ");
        var latest = new HashMap<String, Finding>();
        for (int i = 1; i < tokens.length; i++) {
            var parts = tokens[i].split("/");
            var incoming = new Finding(Integer.parseInt(parts[1]), parts[2]);
            latest.merge(parts[0], incoming,
                    (a,b) -> a.revision() > b.revision() ? a : b);
        }
        var open = new TreeSet<String>();
        for (String id : tokens[0].split(",")) {
            var item = latest.get(id);
            if (item == null || !item.result().equals("pass")) open.add(id);
        }
        return open.isEmpty() ? "REVIEW" : "OPEN " + String.join(",", open);
    }
}
