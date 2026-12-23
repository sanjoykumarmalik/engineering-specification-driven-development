import java.util.HashMap;
import java.util.Map;

/** Sequential examples for already authenticated and validated commands. */
public final class RetryDecision {
    record Scope(String subject, String key) {}
    record Purchase(Map<String, Integer> basket, int order) {}
    private final Map<Scope, Purchase> accepted = new HashMap<>();
    private int next = 1;

    String submit(String subject, String key, Map<String, Integer> basket, boolean available) {
        var scope = new Scope(subject, key);
        Purchase prior = key == null ? null : accepted.get(scope);
        if (prior != null) {
            return prior.basket().equals(basket) ? "REPLAY " + prior.order() : "MISMATCH";
        }
        if (!available) return "SHORTAGE";
        var purchase = new Purchase(Map.copyOf(basket), next++);
        if (key != null) accepted.put(scope, purchase);
        return "CREATED " + purchase.order();
    }

    private static void expect(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError(expected + " vs " + actual);
        System.out.println("PASS " + actual);
    }

    public static void main(String[] args) {
        var model = new RetryDecision();
        var original = Map.of("A", 2, "B", 1);
        var reverse = Map.of("B", 1, "A", 2);
        var different = Map.of("A", 1, "B", 2);
        expect("CREATED 1", model.submit("maya", "k1", original, true));
        expect("REPLAY 1", model.submit("maya", "k1", reverse, false));
        expect("MISMATCH", model.submit("maya", "k1", different, true));
        expect("REPLAY 1", model.submit("maya", "k1", original, true));
        expect("CREATED 2", model.submit("ravi", "k1", original, true));
        expect("CREATED 3", model.submit("maya", "k2", original, true));
        expect("SHORTAGE", model.submit("maya", "k3", original, false));
        expect("CREATED 4", model.submit("maya", "k3", original, true));
        expect("CREATED 5", model.submit("maya", null, original, true));
        expect("CREATED 6", model.submit("maya", null, original, true));
        expect("REPLAY 2", model.submit("ravi", "k1", original, false));
    }
}
