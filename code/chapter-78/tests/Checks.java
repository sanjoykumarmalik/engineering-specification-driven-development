import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;

public final class Checks {
    public static void main(String[] args) throws Exception {
        var lines = Files.readAllLines(Path.of(args[0]));
        if (lines.size() < 3 || !lines.get(0).equals("| ID | Input | Expected | Decision |")
                || !lines.get(1).equals("|" + " :--- |".repeat(4))) {
            throw new IllegalArgumentException("Invalid case table");
        }
        var seen = new HashSet<String>();
        int failures = 0;
        for (String row : lines.subList(2, lines.size())) {
            String[] cells = row.split("\\|", -1);
            if (cells.length != 6 || !cells[0].isEmpty() || !cells[5].isEmpty()) {
                throw new IllegalArgumentException(row);
            }
            for (int i = 1; i <= 4; i++) {
                cells[i] = cells[i].strip();
                if (cells[i].isEmpty()) throw new IllegalArgumentException(row);
            }
            if (!seen.add(cells[1])) throw new IllegalArgumentException("Repeated ID " + cells[1]);
            String actual = FrameworkRelease.run(cells[2]);
            if (cells[3].equals(actual)) System.out.println("PASS " + cells[1]);
            else {
                failures++;
                System.out.println("FAIL " + cells[1] + " expected " + cells[3] + ", saw " + actual);
            }
        }
        System.out.printf("Cases = %d, failures = %d%n", seen.size(), failures);
        if (failures != 0) System.exit(1);
    }
}
