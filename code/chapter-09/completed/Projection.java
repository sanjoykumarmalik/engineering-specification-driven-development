import java.util.*;

public final class Projection {
    public static String run(String input) {
        int version = 0;
        String state = "EMPTY";
        var seen = new HashMap<String,String>();
        var log = new ArrayList<String>();
        for (String event : input.split(" ")) {
            String[] fields = event.split("/");
            String id = fields[0];
            int sequence = Integer.parseInt(fields[1]);
            String type = fields[2];
            String result;
            if (seen.containsKey(id)) {
                result = seen.get(id).equals(event) ? "DUP" : "CONFLICT";
            } else if (sequence <= version) result = "OLD";
            else if (sequence != version + 1) result = "GAP";
            else if (!Set.of("OPEN","CLOSE").contains(type)) result = "UNKNOWN";
            else {
                state = type;
                version = sequence;
                seen.put(id, event);
                result = "APPLY";
            }
            log.add(result);
        }
        return String.join(",", log) + " " + state + "@" + version;
    }
}
