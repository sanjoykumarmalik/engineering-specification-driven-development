import java.util.*;

public final class IssueBridge {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "UNBOUND";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "UNBOUND/reserve" -> "RESERVED";
                case "RESERVED/create" -> "LINKED";
                case "RESERVED/uncertain" -> "LOOKUP";
                case "LOOKUP/found" -> "LINKED";
                case "LINKED/assign" -> "LINKED";
                case "LINKED/concurrent" -> "CONFLICT";
                case "CONFLICT/resolve" -> "LINKED";
                case "LINKED/duplicate" -> "DETACHED";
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
