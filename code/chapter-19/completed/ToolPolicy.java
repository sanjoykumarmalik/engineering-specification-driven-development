import java.util.*;

public final class ToolPolicy {
    public static String run(String input) {
        String[] p = input.split("/");
        String role = p[0], tool = p[1], tenant = p[2], target = p[3];
        if (!tenant.equals(target)) return "DENY";
        if (!Set.of("reviewer","builder").contains(role)) return "DENY";
        if (tool.equals("lookup")) return "ALLOW";
        if (role.equals("builder") && tool.equals("draft")) return "CONFIRM";
        return "DENY";
    }
}
