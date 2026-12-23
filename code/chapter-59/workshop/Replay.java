import java.util.List;

public final class Replay {
    static String observe(String input) {
        String result = Snapshot.run(input);
        if (result.equals("SHOW N/E41@4")) return "show";
        if (result.equals("HIDDEN")) return "hide";
        if (result.equals("REFRESH")) return "refresh";
        return "unexpected";
    }

    public static void main(String[] args) {
        var results = List.of(
            "A/" + observe("N/N/4/4/pending/E41"),
            "B/" + observe("N/N/4/4/withdrawn/E41"),
            "C/" + observe("N/N/4/4/pending/E41"),
            "D/" + observe("N/N/4/5/pending/E41"));
        String actual = String.join(",",results);
        String expected = "A/show,B/hide,C/show,D/refresh";
        String verdict = Parity.run(expected + " " + actual);
        System.out.println(actual);
        System.out.println(verdict);
        if (!verdict.equals("PARITY")) System.exit(1);
    }
}
