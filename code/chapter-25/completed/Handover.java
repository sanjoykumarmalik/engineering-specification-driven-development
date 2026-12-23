import java.util.*;

public final class Handover {
    public static String run(String input) {
        String owner = "M", offered = "-";
        int revision = 3;
        var replies = new ArrayList<String>();
        for (String token : input.split(" ")) {
            var p = token.split("/");
            String action = p[0], actor = p[1];
            boolean current = Integer.parseInt(p[2]) == revision;
            if (!current) replies.add("STALE");
            else if (action.equals("offer") && actor.equals(owner) && offered.equals("-")) {
                offered = p[3];
                revision++;
                replies.add("OFFERED");
            } else if (action.equals("accept") && actor.equals(offered)) {
                owner = actor;
                offered = "-";
                revision++;
                replies.add("ACCEPTED");
            } else replies.add("DENIED");
        }
        return String.join(",", replies) + " owner=" + owner + " pending=" + offered + " v" + revision;
    }
}
