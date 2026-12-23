import java.nio.file.*;
import java.util.*;

public final class Bridge {
    record Review(String requirement, String positive, String negative) {}
    static Map<String,Review> read(Path file) throws Exception {
        var result = new TreeMap<String,Review>();
        for (String row : Files.readAllLines(file)) {
            if (!row.startsWith("Binding ")) continue;
            var p = row.split(" ",-1);
            if (p.length!=4 || !p[1].matches("R[12]") ||
                !p[2].matches("[A-D]") || !p[3].matches("[A-D]"))
                throw new IllegalArgumentException("Malformed binding");
            if (result.putIfAbsent(p[1],new Review(p[1],p[2],p[3]))!=null)
                throw new IllegalArgumentException("Duplicate requirement");
        }
        return result;
    }
    public static void main(String[] args) throws Exception {
        var rows = read(Path.of(args[0]));
        var tokens = rows.values().stream()
            .map(r -> String.join("/",r.requirement(),r.positive(),r.negative())).toList();
        var record = String.join(" ",tokens);
        String result = WitnessCheck.run(record);
        System.out.println(record);
        System.out.println(result);
        if (!result.equals("MATCH")) System.exit(1);
    }
}
