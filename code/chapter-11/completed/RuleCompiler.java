import java.util.*;

public final class RuleCompiler {
    public static String run(String input) {
        Map<String,String> rules = new TreeMap<>();
        for (String token : input.split(" ")) {
            String[] p = token.split("=", -1);
            if (p.length != 2 || !p[0].matches("R[1-9][0-9]*")) return "SYNTAX";
            if (!Set.of("allow","deny","review").contains(p[1])) return "VALUE";
            if (rules.containsKey(p[0])) return "DUPLICATE";
            rules.put(p[0], p[1]);
        }
        return rules.toString();
    }
}
