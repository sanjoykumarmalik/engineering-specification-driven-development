import java.util.*;

public final class WitnessCheck {
    public static String run(String input) {
        Map<String,String> expected = Map.of("R1","A/B", "R2","C/D");
        Set<String> seen = new HashSet<>();
        for (String row : input.split(" ")) {
            var p = row.split("/", -1);
            if (p.length != 3 || !expected.containsKey(p[0])) return "INVALID";
            if (!seen.add(p[0])) return "DUPLICATE";
            if (!expected.get(p[0]).equals(p[1] + "/" + p[2])) return "WRONG " + p[0];
        }
        return seen.equals(expected.keySet()) ? "MATCH" : "INCOMPLETE";
    }
    public static void main(String[] args) throws Exception {
        var file = java.nio.file.Path.of(args[0]);
        var result = run(java.nio.file.Files.readString(file).strip());
        System.out.println(result);
        if (!result.equals("MATCH")) System.exit(1);
    }
}
