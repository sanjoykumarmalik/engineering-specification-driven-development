import java.nio.file.*;
import java.util.*;

public final class Kernel {
    record Key(String state, String event) {}
    private final Map<Key,String> routes;
    private final String initial;

    public Kernel(Path file, String initial) throws Exception {
        var rows = Files.readAllLines(file);
        if (rows.isEmpty() || !rows.getFirst().equals("from\tevent\tto"))
            throw new IllegalArgumentException("Bad header");
        var map = new HashMap<Key,String>();
        for (String row : rows.subList(1,rows.size())) {
            var p = row.split("\t",-1);
            if (p.length != 3 || !p[0].matches("[A-Z]+") ||
                !p[1].matches("[a-z][a-zA-Z]*") || !p[2].matches("[A-Z]+") ||
                p[0].equals("INVALID") || p[2].equals("INVALID"))
                throw new IllegalArgumentException("Bad transition");
            if (map.putIfAbsent(new Key(p[0],p[1]),p[2]) != null)
                throw new IllegalArgumentException("Ambiguous transition");
        }
        if (map.keySet().stream().noneMatch(k -> k.state().equals(initial)))
            throw new IllegalArgumentException("Missing start");
        this.routes = Map.copyOf(map);
        this.initial = initial;
    }

    public String evaluate(List<String> events) {
        String state = initial;
        if (events.isEmpty()) return "INVALID";
        for (String event : events) {
            state = routes.get(new Key(state,event));
            if (state == null) return "INVALID";
        }
        return state;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 3) throw new IllegalArgumentException("policy start events");
        var engine = new Kernel(Path.of(args[0]),args[1]);
        String result = engine.evaluate(Arrays.asList(args).subList(2,args.length));
        System.out.println(result);
        if (result.equals("INVALID")) System.exit(2);
    }
}
