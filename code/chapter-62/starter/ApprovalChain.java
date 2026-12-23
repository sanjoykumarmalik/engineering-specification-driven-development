import java.util.*;

public final class ApprovalChain {
    public static String run(String input) {
        if (input == null || input.isBlank()) return "INVALID";
        String state = "DRAFT";
        for (String event : input.strip().split(" +")) {
            state = switch (state + "/" + event) {
                case "DRAFT/submit" -> "QUEUED";
                case "QUEUED/alias" -> "CONFLICT";
                case "QUEUED/countersign" -> "APPROVED";
                case "APPROVED/edit" -> "APPROVED";
                case "STALE/resubmit" -> "QUEUED";
                case "APPROVED/withdraw" -> "CANCELLED";
                case "APPROVED/claim" -> "CLAIMED";
                case "CLAIMED/receipt" -> "RECORDED";
                default -> "INVALID";
            };
            if (state.equals("INVALID")) break;
        }
        return state;
    }

    public static void main(String[] args) {
        String result = run(String.join(" ", args));
        System.out.println(result);
        if (result.equals("INVALID")) System.exit(2);
    }
}
