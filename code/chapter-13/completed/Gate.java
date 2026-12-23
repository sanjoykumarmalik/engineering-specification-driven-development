import java.util.*;

public final class Gate {
    public static String run(String input) {
        int revision = 0, tested = -1, approved = -1;
        String result = "NONE";
        for (String e : input.split(" ")) {
            switch (e) {
                case "EDIT" -> revision++;
                case "TEST" -> tested = revision;
                case "FAIL" -> { tested = -1; approved = -1; }
                case "APPROVE" -> { if (tested == revision) approved = revision; }
                case "ASK" -> result = (tested == revision && approved == revision)
                        ? "READY" : "BLOCK";
                default -> throw new IllegalArgumentException(e);
            }
        }
        return result + "@" + revision;
    }
}
