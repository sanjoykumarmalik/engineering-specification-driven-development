import java.nio.file.*;
import java.util.*;

public class Probe {
    record Step(String from, String event) {}

    public static void main(String[] paths) throws Exception {
        int total = 0;
        for (String path : paths) {
            Path file = Path.of(path);
            Path lab = file.getParent().getParent();
            String name = file.getFileName().toString().replace(".java", "");
            var run = Class.forName(name).getMethod("run", String.class);
            var rows = Files.readAllLines(lab.resolve("workshop/policy.tsv"));
            String start = rows.get(1).split("\t")[0];
            Map<Step,String> policy = new HashMap<>();
            for (String row : rows.subList(1, rows.size())) {
                String[] cells = row.split("\t");
                if (policy.put(new Step(cells[0], cells[1]), cells[2]) != null)
                    throw new IllegalArgumentException("Duplicate rule " + row);
            }
            int invalid = 0, same = 0, changed = 0;
            var cases = Files.readAllLines(lab.resolve("specifications/cases.md"));
            for (String row : cases.subList(2, cases.size())) {
                String[] cells = row.split("\\|");
                String original = cells[3].trim();
                if (original.equals("INVALID")) continue;
                var events = List.of(cells[2].trim().split("\\s+"));
                if (events.size() < 2) continue;
                for (int i = 0; i < events.size(); i++) {
                    var rest = new ArrayList<>(events);
                    rest.remove(i);
                    String expected = start;
                    for (String event : rest)
                        expected = policy.getOrDefault(new Step(expected, event), "INVALID");
                    String input = String.join(" ", rest);
                    Object actual = run.invoke(null, input);
                    if (!expected.equals(actual))
                        throw new AssertionError(name + " " + input + " expected " + expected + " got " + actual);
                    if (expected.equals("INVALID")) invalid++;
                    else if (expected.equals(original)) same++;
                    else changed++;
                }
            }
            System.out.printf("%s invalid=%d same=%d changed=%d%n", lab.getFileName(), invalid, same, changed);
            total += invalid + same + changed;
        }
        if (paths.length != 20 || total != 471) throw new AssertionError("Check fixture coverage");
        System.out.println(total + " probes matched the policy tables.");
    }
}
