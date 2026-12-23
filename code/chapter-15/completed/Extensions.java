import java.util.*;

public final class Extensions {
    public static String run(String input) {
        Set<String> names = new HashSet<>();
        var order = new TreeMap<Integer,String>();
        for (String entry : input.split(" ")) {
            var fields = entry.split("/");
            String name = fields[0];
            if (!names.add(name)) return "NAME_COLLISION";
            if (!fields[1].equals("1")) return "INCOMPATIBLE";
            if (!Set.of("read","report").contains(fields[2])) return "DENIED";
            int rank = Integer.parseInt(fields[3]);
            if (order.putIfAbsent(rank, name) != null) return "ORDER_COLLISION";
        }
        return String.join(">", order.values());
    }
}
