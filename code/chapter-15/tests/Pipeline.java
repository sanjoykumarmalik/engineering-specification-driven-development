public final class Pipeline {
    static String evaluate(String rules, String plugins, String history) {
        String policy = RuleCompiler.run(rules);
        if (!policy.equals("{R1=allow}")) return "STOP policy";
        if (!Extensions.run(plugins).equals("lint>report")) return "STOP registry";
        if (!Impact.run("A:B>C,A>B").equals("A,B,C")) return "STOP impact";
        if (!Gate.run(history).startsWith("READY@")) return "STOP evidence";
        return Recovery.run("SAVE LOST CRASH ACK");
    }
    static void check(String expected, String actual) {
        if (!expected.equals(actual)) throw new AssertionError(actual);
        System.out.println("PASS " + actual);
    }
    public static void main(String[] args) {
        String ok = "lint/1/read/1 report/1/report/2";
        String ready = "TEST APPROVE ASK";
        check("STOP policy", evaluate("R1=deny R1=allow", ok, ready));
        check("STOP registry", evaluate("R1=allow", "lint/1/read/1 report/1/report/1", ready));
        check("STOP evidence", evaluate("R1=allow", ok, "TEST APPROVE EDIT TEST ASK"));
        check("DONE/2/1", evaluate("R1=allow", ok, ready));
    }
}
