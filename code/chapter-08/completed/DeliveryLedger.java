import java.util.*;

public final class DeliveryLedger {
    record Key(String tenant, String request) {}
    record Receipt(String recipient, int number) {}

    public static String run(String input) {
        Map<Key,Receipt> saved = new LinkedHashMap<>();
        var results = new ArrayList<String>();
        for (String event : input.split(" ")) {
            String[] p = event.split("/");
            var key = new Key(p[0], p[1]);
            var prior = saved.get(key);
            String result;
            if (prior == null) {
                var receipt = new Receipt(p[2], saved.size() + 1);
                saved.put(key, receipt);
                result = "201#" + receipt.number();
            } else if (prior.recipient().equals(p[2])) {
                result = "200#" + prior.number();
            } else {
                result = "409";
            }
            results.add(p.length == 4 && p[3].equals("lost") ? "?" : result);
        }
        return String.join(",", results) + " jobs=" + saved.size();
    }
}
