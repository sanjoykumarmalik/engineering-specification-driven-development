import java.util.Objects;

public final class Desk {
    record Session(String tenant, String site, String role) {}
    record Offer(String tenant, String site, String episode, String status,
                 String revision, String owner, String target) {}
    record Label(String tenant, String site, String episode, String revision) {}

    static String view(Session s, Offer o, Label l) {
        // The classroom adapter accepts validated, non-null, slash-free fields.
        if (!o.tenant().equals(l.tenant()) || !o.site().equals(l.site()) ||
            !o.episode().equals(l.episode())) return "DENY";
        var outcome = Boundary.run(String.join("/", s.tenant(), s.site(), s.role(),
            o.tenant(), o.site(), o.status(), o.revision(), l.revision()));
        if (!outcome.equals("SHOW")) return outcome;
        String result = Snapshot.run(String.join("/", o.site(), l.site(),
            o.revision(), l.revision(), o.status(), o.episode()));
        if (!result.startsWith("SHOW ")) return "DENY";
        return o.owner()+" still owns "+result.substring(5)+". "+
               o.target()+" has not accepted.";
    }

    static void check(String expected, String actual) {
        if (!Objects.equals(expected,actual)) throw new AssertionError(expected);
    }
    public static void main(String[] args) {
        var s = new Session("T","N","supervisor");
        var o = new Offer("T","N","E41","pending","4","Meera","Ravi");
        var l = new Label("T","N","E41","4");
        check("Meera still owns N/E41@4. Ravi has not accepted.",view(s,o,l));
        check("DENY",view(new Session("U","N","supervisor"),o,l));
        check("DENY",view(s,o,new Label("U","N","E41","4")));
        check("DENY",view(s,o,new Label("T","N","E42","4")));
        check("REFRESH",view(s,o,new Label("T","N","E41","5")));
        check("HIDDEN",view(s,new Offer("T","N","E41","withdrawn","5","Meera","Ravi"),l));
        check("DENY",view(new Session("T","N","observer"),o,l));
        System.out.println("PASS 7 desk decisions");
    }
}
