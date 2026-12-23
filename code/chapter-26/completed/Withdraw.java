import java.util.*;

public final class Withdraw {
    public static String run(String input) {
        String owner = "M", pending = "R";
        int version = 4;
        var log = new StringJoiner(",");
        for (String token : input.split(" ")) {
            String[] p = token.split("/");
            boolean take = p[0].equals("accept");
            String permitted = take ? pending : owner;
            if (Integer.parseInt(p[2]) != version) log.add("STALE");
            else if (pending.equals("-") || !p[1].equals(permitted)) log.add("DENIED");
            else {
                if (take) owner = pending;
                pending = "-";
                version++;
                log.add(take ? "ACCEPTED" : "WITHDRAWN");
            }
        }
        return log + " " + owner + "/" + pending + "/" + version;
    }
}
