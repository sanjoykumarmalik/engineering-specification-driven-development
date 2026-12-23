import java.util.*;

public final class TemplateChoice {
    public static String run(String input) {
        var p = input.split(" ");
        var names = List.of("PROJECT","PRESET","CORE");
        for (int i=0;i<3;i++) {
            if (p[i].equals("-")) continue;
            if (p[i].equals("bad")) continue;
            return names.get(i)+" "+p[i];
        }
        return "MISSING";
    }
}
