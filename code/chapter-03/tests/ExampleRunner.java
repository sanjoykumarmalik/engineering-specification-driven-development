import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

public final class ExampleRunner {
    private static final String HEADER =
            "| ID | Requests | Replies | Stage | Address | Version | Pending |";
    private static final String ALIGN =
            "| :--- | :--- | :--- | :--- | :--- | :--- | :--- |";

    record Request(AddressOrder.Action action, int version) {}
    record Outcome(List<AddressOrder.Reply> replies, AddressOrder.State state) {}
    record Example(String id, List<Request> requests, Outcome expected) {}

    private static int version(String text) {
        if (!text.matches("0|[1-9][0-9]*")) throw new IllegalArgumentException("Invalid version: " + text);
        return Integer.parseInt(text);
    }

    private static Request request(String token) {
        String[] parts = token.split("@", -1);
        if (parts.length != 2) throw new IllegalArgumentException("Invalid request: " + token);
        return new Request(AddressOrder.Action.valueOf(parts[0]), version(parts[1]));
    }

    private static <T> List<T> tokens(String cell, Function<String,T> parse) {
        return List.of(cell.split(" +")).stream().map(parse).toList();
    }

    static List<Example> read(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        if (lines.size() < 3 || !lines.get(0).equals(HEADER) || !lines.get(1).equals(ALIGN)) {
            throw new IllegalArgumentException("Expected the exact table header and at least one row");
        }
        var ids = new HashSet<String>();
        var examples = new ArrayList<Example>();
        for (int i = 2; i < lines.size(); i++) {
            try {
                String[] c = lines.get(i).split("\\|", -1);
                if (c.length != 9 || !c[0].isEmpty() || !c[8].isEmpty()) {
                    throw new IllegalArgumentException("Expected seven cells with outer pipes");
                }
                for (int j = 1; j <= 7; j++) {
                    c[j] = c[j].strip();
                    if (c[j].isEmpty()) throw new IllegalArgumentException("Empty cell " + j);
                }
                if (!c[1].matches("A[0-9]{2,}") || !ids.add(c[1])) {
                    throw new IllegalArgumentException("Invalid or duplicate ID: " + c[1]);
                }
                var requests = tokens(c[2], ExampleRunner::request);
                var replies = tokens(c[3], AddressOrder.Reply::valueOf);
                if (requests.size() != replies.size()) {
                    throw new IllegalArgumentException("Each request needs one reply");
                }
                var state = new AddressOrder.State(AddressOrder.Stage.valueOf(c[4]),
                        AddressOrder.Address.valueOf(c[5]), version(c[6]),
                        tokens(c[7], AddressOrder.Job::valueOf));
                examples.add(new Example(c[1], requests, new Outcome(replies, state)));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Line " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return List.copyOf(examples);
    }

    private static Outcome run(List<Request> requests) {
        var order = new AddressOrder();
        var replies = new ArrayList<AddressOrder.Reply>();
        for (Request r : requests) replies.add(order.apply(r.action(), r.version()));
        return new Outcome(replies, order.inspect());
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Supply one examples file");
            System.exit(2);
        }
        List<Example> examples;
        try {
            examples = read(Path.of(args[0]));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Invalid examples: " + e.getMessage());
            System.exit(2);
            return;
        }
        int failures = 0;
        for (Example example : examples) {
            Outcome actual = run(example.requests());
            if (actual.equals(example.expected())) {
                System.out.println("PASS " + example.id());
            } else {
                failures++;
                System.out.println("FAIL " + example.id());
                System.out.println("  expected " + example.expected());
                System.out.println("  observed " + actual);
            }
        }
        System.out.printf("Examples = %d, failures = %d%n", examples.size(), failures);
        if (failures != 0) System.exit(1);
    }
}
