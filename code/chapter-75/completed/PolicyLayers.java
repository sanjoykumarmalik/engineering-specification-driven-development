import java.util.*;

public final class PolicyLayers {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "EMPTY";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "EMPTY/base" -> "BASED";
                case "BASED/unknown" -> "CONFLICT";
                case "BASED/merge" -> "COMPOSED";
                case "COMPOSED/weaken" -> "CONFLICT";
                case "COMPOSED/strengthen" -> "STRICT";
                case "STRICT/freeze" -> "FROZEN";
                case "COMPOSED/freeze" -> "FROZEN";
                case "FROZEN/drift" -> "STALE";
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
