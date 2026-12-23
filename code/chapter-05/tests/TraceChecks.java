import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class TraceChecks {
    private static final PrinterAdapter.Device OLD = PrinterAdapter.Device.LEGACY;
    private static final PrinterAdapter.Device NEW = PrinterAdapter.Device.REPLACEMENT;
    private static final PrinterAdapter.Signal OK = PrinterAdapter.Signal.OK;
    private static final PrinterAdapter.Signal DONE = PrinterAdapter.Signal.COMPLETE;
    private static final PrinterAdapter.Signal OFF = PrinterAdapter.Signal.OFFLINE;

    record Case(String rule, PrinterAdapter.Device device, String component,
                String setup, String job, int version, PrinterAdapter.Signal signal,
                String expected) {}
    private static final Map<String, Case> cases = new LinkedHashMap<>();

    private static void add(String id, String rule, PrinterAdapter.Device device,
                            String setup, String job, int version,
                            PrinterAdapter.Signal signal, String expected) {
        String component = setup.equals("HOLD") || setup.equals("RETIRED")
                ? "LabelGate" : "PrinterAdapter";
        var test = new Case(rule, device, component, setup, job, version, signal, expected);
        if (cases.putIfAbsent(id, test) != null) throw new IllegalArgumentException(id);
    }

    private static void register() {
        add("T01","P1",OLD,"CLAIM","J81",8,OK,  "ACCEPTED PRINTED 8 ACCEPTED");
        add("T02","P2",NEW,"CLAIM","J81",8,OK,  "NONE CLAIMED 8 REJECTED");
        add("T03","P3",NEW,"CLAIM","J81",8,DONE,"ACCEPTED PRINTED 8 ACCEPTED");
        add("T04","P4",NEW,"CLAIM","J82",8,DONE,"NONE CLAIMED 8 REJECTED");
        add("T05","P4",NEW,"CLAIM","J81",7,DONE,"NONE CLAIMED 8 REJECTED");
        add("T06","P5",NEW,"HOLD","J81",8,DONE,"REJECTED HELD 8 REJECTED");
        add("T07","P6",NEW,"RETIRED","J81",8,DONE,"REJECTED QUEUED 9 REJECTED");
        add("T08","P7",NEW,"CLAIM","J81",8,OFF,"NONE CLAIMED 8 REJECTED");
        add("T09","P3",NEW,"TIMEOUT","J81",8,DONE,"ACCEPTED PRINTED 8 ACCEPTED");
        add("T10","P1",OLD,"CLAIM","J81",8,DONE,"NONE CLAIMED 8 REJECTED");
    }

    private static String observe(Case test) {
        var gate = new LabelGate();
        gate.apply(LabelGate.Event.CLAIM, 8);
        switch (test.setup()) {
            case "CLAIM" -> { }
            case "TIMEOUT" -> gate.apply(LabelGate.Event.TIMEOUT, 8);
            case "HOLD", "RETIRED" -> {
                gate.apply(LabelGate.Event.CORRECT, 8);
                if (test.setup().equals("RETIRED")) gate.apply(LabelGate.Event.RETIRE, 8);
            }
            default -> throw new IllegalArgumentException(test.setup());
        }
        var adapter = new PrinterAdapter(test.device(), "J81", 8);
        var notice = new PrinterAdapter.Notice(test.job(), test.version(), test.signal());
        var reply = adapter.receive(notice, gate).map(Enum::name).orElse("NONE");
        var before = gate.inspect();
        var release = gate.apply(LabelGate.Event.RELEASE, 8);
        return reply + " " + before.phase() + " " + before.revision() + " " + release;
    }

    private static List<String> validate(Path file) throws Exception {
        List<String> lines = Files.readAllLines(file);
        if (lines.size() < 3 || !lines.get(0).equals("| Rule | Device | Component | Check | Owner |")
                || !lines.get(1).equals("|" + " :--- |".repeat(5))) {
            throw new IllegalArgumentException("Bad header or empty trace");
        }
        var ids = new LinkedHashSet<String>();
        for (String line : lines.subList(2, lines.size())) {
            String[] c = line.split("\\|", -1);
            if (c.length != 7 || !c[0].isEmpty() || !c[6].isEmpty() || c[5].isBlank()) {
                throw new IllegalArgumentException("Malformed row " + line);
            }
            String id = c[4].strip();
            Case test = cases.get(id);
            if (test == null || !ids.add(id) || !test.rule().equals(c[1].strip())
                    || !test.device().name().equals(c[2].strip())
                    || !test.component().equals(c[3].strip())) {
                throw new IllegalArgumentException("Unknown, repeated or mismatched check " + id);
            }
        }
        var missing = new LinkedHashSet<>(cases.keySet());
        missing.removeAll(ids);
        if (!missing.isEmpty()) throw new IllegalArgumentException("Missing checks " + missing);
        return List.copyOf(ids);
    }

    public static void main(String[] args) {
        register();
        List<String> ids;
        try {
            ids = validate(Path.of(args[0]));
        } catch (Exception e) {
            System.err.println("TRACE ERROR " + e.getMessage());
            System.exit(2);
            return;
        }
        int failures = 0;
        for (String id : ids) {
            Case test = cases.get(id);
            String actual = observe(test);
            String label = id + " " + test.rule() + " " + test.device();
            if (test.expected().equals(actual)) System.out.println("PASS " + label);
            else {
                failures++;
                System.out.println("FAIL " + label + " expected " + test.expected() + ", saw " + actual);
            }
        }
        System.out.printf("Checks = %d, failures = %d%n", ids.size(), failures);
        System.out.println("E3 field evidence = PENDING");
        if (failures != 0) System.exit(1);
    }
}
