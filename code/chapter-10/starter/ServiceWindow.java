import java.util.*;

public final class ServiceWindow {
    public static String run(String input) {
        int due = 0, timely = 0, cents = 0;
        for (String row : input.split(" ")) {
            String[] f = row.split("/");
            cents += Integer.parseInt(f[1]);
            if (f[0].equals("EXEMPT")) continue;
            if (f[0].equals("MISS")) continue;
            due++;
            if (!f[0].equals("MISS") && Integer.parseInt(f[0]) <= 30) timely++;
        }
        String quality = due == 0 ? "NO_DATA" : 100L * timely >= 95L * due ? "PASS" : "FAIL";
        String unit = timely == 0 ? "NA" : String.format(Locale.ROOT, "%.2f", (double)cents / timely);
        return quality + " " + timely + "/" + due + " cents=" + unit;
    }
}
