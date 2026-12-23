import java.util.*;

public final class ClaimDesk {
    public static String run(String input) {
        String owner = "-";
        int version = 1;
        boolean open = true;
        var replies = new ArrayList<String>();
        for (String event : input.split(" ")) {
            if (event.equals("close")) {
                if (open) { open = false; version++; }
                replies.add("CLOSED");
                continue;
            }
            var p = event.split("@");
            if (!open) replies.add("CLOSED");
            else if (Integer.parseInt(p[1]) != version) replies.add("STALE");
            else if (!owner.equals("-")) replies.add("TAKEN");
            else { owner = p[0]; version++; replies.add("ACCEPT"); }
        }
        return String.join(",", replies) + " " + owner + "@" + version;
    }
}
