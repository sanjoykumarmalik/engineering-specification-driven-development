import java.util.*;

public final class SectionOrder {
    public static String run(String input) {
        var ids = List.of(input.split(" "));
        if (Collections.frequency(ids, "invariants") != 1) return "ANCHOR";
        if (Collections.frequency(ids, "ownership") != 1) return "SECTION";
        int delta = ids.indexOf("ownership") - ids.indexOf("invariants");
        return delta == 1 ? "OK" : "ORDER";
    }
}
