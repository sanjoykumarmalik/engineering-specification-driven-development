import java.util.*;

public final class StoryGate {
    public static String run(String input) {
        Set<String> seen = new HashSet<>();
        for (String clause : input.split(" ")) {
            String[] p = clause.split("/", -1);
            if (p.length != 3 || !p[0].matches("AC[1-9][0-9]*")) return "FORMAT";
            if (!seen.add(p[0])) return "DUPLICATE " + p[0];
            if (p[1].equals("-") || p[2].equals("-")) return "GAP " + p[0];
            if (p[1].equals(p[2])) return "REUSED " + p[0];
            if (!p[1].matches("C[0-9]+") || !p[2].matches("C[0-9]+")) return "FORMAT";
        }
        return "MAPPED";
    }
    public static void main(String[] args) throws Exception {
        String input = java.nio.file.Files.readString(java.nio.file.Path.of(args[0])).strip();
        String result = run(input);
        System.out.println(result);
        if (!result.equals("MAPPED")) System.exit(1);
    }
}
