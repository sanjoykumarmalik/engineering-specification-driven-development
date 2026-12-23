import java.nio.file.*;
import java.util.*;

public final class Compare {
    public static void main(String[] args) throws Exception {
        Path code = Path.of(args[0]);
        int total = 0;
        for (int chapter = 61; chapter <= 80; chapter++) {
            Path lab = code.resolve("chapter-" + chapter);
            Path policy = lab.resolve("workshop/policy.tsv");
            String start = Files.readAllLines(policy).get(1).split("\t")[0];
            Kernel kernel = new Kernel(policy,start);
            var cases = Files.readAllLines(lab.resolve("specifications/cases.md"));
            for (String row : cases.subList(2,cases.size())) {
                String[] cells = row.split("\\|",-1);
                var observed = kernel.evaluate(List.of(cells[2].strip().split(" ")));
                if (!observed.equals(cells[3].strip()))
                    throw new AssertionError(chapter + " " + cells[1]);
                total++;
            }
        }
        System.out.println("PASS " + total + " table cases through Kernel");
    }
}
