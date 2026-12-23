import java.util.*;

public final class Parity {
    private static String inspect(String report) {
        var oracle = Map.of("A","show","B","hide","C","show","D","refresh");
        var seen = new TreeMap<String,String>();
        for (var record : report.split(",", -1)) {
            var p = record.split("/", -1);
            if (p.length!=2 || !oracle.containsKey(p[0]) ||
                seen.putIfAbsent(p[0],p[1])!=null) return "INVALID";
        }
        if (seen.size()!=oracle.size()) return "MISSING";
        for (var key : seen.keySet())
            if (!oracle.get(key).equals(seen.get(key))) return "WRONG "+key;
        return "OK";
    }
    public static String run(String input) {
        var p = input.split(" ");
        if (p[0].equals(p[1])) return "PARITY";
        var a = inspect(p[0]);
        if (!a.equals("OK")) return "LEFT "+a;
        var b = inspect(p[1]);
        return b.equals("OK") ? "PARITY" : "RIGHT "+b;
    }
}
