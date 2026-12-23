import java.util.*;

public final class TaskProof {
    public static String run(String input) {
        var p = input.split(" ");
        var gaps = new TreeSet<String>();
        for (int i = 1; i < p.length; i++) {
            var t = p[i].split("/");
            boolean done = t[1].equals("done");
            boolean current = p[0].equals(t[2]);
            if (!done || !current || !t[3].equals("pass")) gaps.add(t[0]);
        }
        return gaps.isEmpty() ? "REVIEW" : "OPEN " + String.join(",", gaps);
    }
}
