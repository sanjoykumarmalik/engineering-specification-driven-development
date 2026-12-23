import java.util.*;

public final class ArtifactLineage {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "IDEA";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "IDEA/baseline" -> "SPECIFIED";
                case "SPECIFIED/implement" -> "SOURCED";
                case "SOURCED/package" -> "BUILT";
                case "BUILT/mismatch" -> "UNBOUND";
                case "BUILT/attest" -> "VERIFIED";
                case "VERIFIED/rebuild" -> "VERIFIED";
                case "VERIFIED/promote" -> "DEPLOYED";
                case "DEPLOYED/observe" -> "CONFIRMED";
                default -> "INVALID";
            };
            if (state.equals("INVALID")) break;
        }
        return state;
    }

    public static void main(String[] args) {
        String result = run(String.join(" ", args));
        System.out.println(result);
        if (result.equals("INVALID")) System.exit(2);
    }
}
