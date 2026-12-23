import java.util.*;

public final class ContextPack {
    public static String run(String input) {
        String[] parts = input.split(":");
        int budget = Integer.parseInt(parts[0]);
        var sizes = new HashMap<String,Integer>();
        for (String item : parts[1].split(" ")) {
            var pair = item.split("/");
            sizes.put(pair[0], Integer.parseInt(pair[1]));
        }
        var pack = new ArrayList<String>();
        for (String key : List.of("rule","case","code","log","history")) {
            boolean essential = Set.of("rule","case","code").contains(key);
            if (!sizes.containsKey(key) || sizes.get(key) > budget) {
                if (essential) return "INCOMPLETE";
                continue;
            }
            pack.add(key);
            budget -= sizes.get(key);
        }
        return String.join(",",pack);
    }
}
