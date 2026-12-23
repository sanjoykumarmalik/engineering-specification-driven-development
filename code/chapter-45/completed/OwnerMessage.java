import java.util.*;

public final class OwnerMessage {
    public static String run(String input) {
        var fields = input.split("/");
        String episode = fields[0];
        String owner = fields[1];
        String target = fields[2];
        if (!fields[3].equals("pending")) return "HIDDEN";
        return owner + " still owns " + episode + ". " + target + " has not accepted.";
    }
}
