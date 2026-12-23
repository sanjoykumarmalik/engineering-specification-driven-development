import java.util.*;

public final class Principle {
    public static String run(String input) {
        var p = input.split(" ");
        var labels = new HashSet<>(Arrays.asList(p).subList(1,p.length));
        if (!Set.of("docs","display","write").contains(p[0])) return "CLASSIFY";
        if (!labels.contains("owner")) return "OWNER";
        if (p[0].equals("display") && !labels.contains("refusal")) return "REFUSAL";
        if (p[0].equals("write") && !labels.contains("recovery")) return "RECOVERY";
        return "REVIEW";
    }
}
