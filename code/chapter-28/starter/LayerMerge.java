import java.util.*;

public final class LayerMerge {
    public static String run(String input) {
        String scalar = "default";
        var facts = new ArrayList<String>();
        for (String token : input.split(" ")) {
            String[] p = token.split("/");
            if (!p[0].equals("-")) scalar = p[0];
            if (!p[1].equals("-")) { facts.clear(); facts.add(p[1]); }
        }
        return scalar + ":" + String.join(",", facts);
    }
}
