import java.util.*;

public final class ReminderWindow {
    public static String run(String input) {
        var p = input.split("/");
        long age = Long.parseLong(p[2]) - Long.parseLong(p[1]);
        if (age < 0) return "CLOCK";
        if (!p[0].equals("pending")) return "CLOSED";
        return age >= 300 ? "DUE" : "WAIT";
    }
}
