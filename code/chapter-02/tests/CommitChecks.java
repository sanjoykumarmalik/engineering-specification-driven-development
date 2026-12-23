import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class CommitChecks {
    private static final OrderStore.Key NORTH = new OrderStore.Key("north", 407);
    private static final OrderStore.Action CANCEL = OrderStore.Action.CANCEL;
    private static final OrderStore.Action PACK = OrderStore.Action.PACK;
    private static final OrderStore.Result OK = OrderStore.Result.APPLIED;
    private static final OrderStore.Result LATE = OrderStore.Result.TOO_LATE;
    private static final OrderStore.Result DONE = OrderStore.Result.ALREADY_CANCELLED;
    private static final OrderStore.Result ABSENT = OrderStore.Result.NOT_FOUND;
    private static final OrderStore.Snapshot PLACED = new OrderStore.Snapshot(
            NORTH, 7, CancellationPolicy.Stage.PLACED, List.of());
    private static final OrderStore.Snapshot PACKING = new OrderStore.Snapshot(
            NORTH, 8, CancellationPolicy.Stage.PACKING, List.of(OrderStore.Intent.START_PACKING));
    private static final OrderStore.Snapshot CANCELLED = new OrderStore.Snapshot(
            NORTH, 8, CancellationPolicy.Stage.CANCELLED,
            List.of(OrderStore.Intent.CONFIRM_CANCELLATION, OrderStore.Intent.REQUEST_REFUND));
    private static int checks, failures;

    private static OrderStore fresh() {
        return new OrderStore(NORTH, 7, CancellationPolicy.Stage.PLACED);
    }

    private static void check(String name, OrderStore store, List<OrderStore.Result> results,
                              List<OrderStore.Result> expected, OrderStore.Snapshot target) {
        checks++;
        var actual = store.inspect();
        if (results.equals(expected) && actual.equals(target)) {
            System.out.println("PASS " + name);
        } else {
            failures++;
            System.out.println("FAIL " + name);
            System.out.println("  expected " + expected + " " + target);
            System.out.println("  observed " + results + " " + actual);
        }
    }

    private static void pair(String name, OrderStore.Action first, OrderStore.Action second,
                             OrderStore.Result loser, OrderStore.Snapshot target) {
        var store = fresh();
        long seenByBoth = store.inspect().version();
        var a = store.attempt(NORTH, seenByBoth, first);
        var b = store.attempt(NORTH, seenByBoth, second);
        check(name, store, List.of(a, b), List.of(OK, loser), target);
    }

    private static void reject(String name, OrderStore.Key key, long version,
                               OrderStore.Result expected) {
        var store = fresh();
        var actual = store.attempt(key, version, CANCEL);
        check(name, store, List.of(actual), List.of(expected), PLACED);
    }

    private static void competingTasks() throws Exception {
        var store = fresh();
        try (var pool = Executors.newFixedThreadPool(2)) {
            var cancel = pool.submit(() -> store.attempt(NORTH, 7, CANCEL));
            var pack = pool.submit(() -> store.attempt(NORTH, 7, PACK));
            var c = cancel.get(5, TimeUnit.SECONDS);
            var p = pack.get(5, TimeUnit.SECONDS);
            boolean cancelWon = c == OK;
            check("R10-two-tasks", store, List.of(c, p),
                  cancelWon ? List.of(OK, DONE) : List.of(LATE, OK),
                  cancelWon ? CANCELLED : PACKING);
        }
    }

    public static void main(String[] args) throws Exception {
        var store = fresh();
        check("R01-cancel", store, List.of(store.attempt(NORTH, 7, CANCEL)),
              List.of(OK), CANCELLED);
        store = fresh();
        check("R02-pack", store, List.of(store.attempt(NORTH, 7, PACK)), List.of(OK), PACKING);
        pair("R03-pack-first", PACK, CANCEL, LATE, PACKING);
        pair("R04-cancel-first", CANCEL, PACK, DONE, CANCELLED);
        pair("R05-repeat-cancel", CANCEL, CANCEL, DONE, CANCELLED);
        pair("R06-repeat-pack", PACK, PACK, LATE, PACKING);
        reject("R07-old-version", NORTH, 6, OrderStore.Result.STALE);
        reject("R08-other-tenant", new OrderStore.Key("south", 407), 7, ABSENT);
        reject("R09-other-order", new OrderStore.Key("north", 408), 7, ABSENT);
        competingTasks();
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
