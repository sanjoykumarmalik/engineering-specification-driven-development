import java.util.*;

public final class Compatibility {
    public static String run(String input) {
        var p = input.split(" ");
        if (!p[0].equals("blocked,ready,reject")) return "BASELINE";
        
        return p[1].equals(p[0]) ? "REVIEW" : "DRIFT";
    }
}
