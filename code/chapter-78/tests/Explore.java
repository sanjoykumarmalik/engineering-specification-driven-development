import java.util.*;

public final class Explore {
    private static int checks;
    private static int failures;

    private static void expect(String input, String expected) {
        checks++;
        String actual = FrameworkRelease.run(input);
        if (!expected.equals(actual)) {
            if (failures++ == 0) {
                System.out.println("First discrepancy for " + input);
                System.out.println("Expected " + expected + ", saw " + actual);
            }
        }
    }

    public static void main(String[] args) {
        expect("accept","INVALID");
        expect("package","SEALED");
        expect("pilot","INVALID");
        expect("regression","INVALID");
        expect("restore","INVALID");
        expect("retire","INVALID");
        expect("unknown","INVALID");
        expect("unsafe","INVALID");
        expect("verify","INVALID");
        expect("package accept","INVALID");
        expect("package package","INVALID");
        expect("package pilot","INVALID");
        expect("package regression","INVALID");
        expect("package restore","INVALID");
        expect("package retire","INVALID");
        expect("package unknown","INVALID");
        expect("package unsafe","INVALID");
        expect("package verify","TESTED");
        expect("package verify accept","INVALID");
        expect("package verify package","INVALID");
        expect("package verify pilot","CANARY");
        expect("package verify regression","INVALID");
        expect("package verify restore","INVALID");
        expect("package verify retire","INVALID");
        expect("package verify unknown","INVALID");
        expect("package verify unsafe","HOLD");
        expect("package verify verify","INVALID");
        expect("package verify unsafe accept","INVALID");
        expect("package verify unsafe package","INVALID");
        expect("package verify unsafe pilot","INVALID");
        expect("package verify unsafe regression","INVALID");
        expect("package verify unsafe restore","INVALID");
        expect("package verify unsafe retire","INVALID");
        expect("package verify unsafe unknown","INVALID");
        expect("package verify unsafe unsafe","INVALID");
        expect("package verify unsafe verify","INVALID");
        expect("package verify pilot accept","RELEASED");
        expect("package verify pilot package","INVALID");
        expect("package verify pilot pilot","INVALID");
        expect("package verify pilot regression","ROLLBACK");
        expect("package verify pilot restore","INVALID");
        expect("package verify pilot retire","INVALID");
        expect("package verify pilot unknown","INVALID");
        expect("package verify pilot unsafe","INVALID");
        expect("package verify pilot verify","INVALID");
        expect("package verify pilot regression accept","INVALID");
        expect("package verify pilot regression package","INVALID");
        expect("package verify pilot regression pilot","INVALID");
        expect("package verify pilot regression regression","INVALID");
        expect("package verify pilot regression restore","RESTORED");
        expect("package verify pilot regression retire","INVALID");
        expect("package verify pilot regression unknown","INVALID");
        expect("package verify pilot regression unsafe","INVALID");
        expect("package verify pilot regression verify","INVALID");
        expect("package verify pilot regression restore accept","INVALID");
        expect("package verify pilot regression restore package","INVALID");
        expect("package verify pilot regression restore pilot","INVALID");
        expect("package verify pilot regression restore regression","INVALID");
        expect("package verify pilot regression restore restore","INVALID");
        expect("package verify pilot regression restore retire","INVALID");
        expect("package verify pilot regression restore unknown","INVALID");
        expect("package verify pilot regression restore unsafe","INVALID");
        expect("package verify pilot regression restore verify","INVALID");
        expect("package verify pilot accept accept","INVALID");
        expect("package verify pilot accept package","INVALID");
        expect("package verify pilot accept pilot","INVALID");
        expect("package verify pilot accept regression","INVALID");
        expect("package verify pilot accept restore","INVALID");
        expect("package verify pilot accept retire","RETIRED");
        expect("package verify pilot accept unknown","INVALID");
        expect("package verify pilot accept unsafe","INVALID");
        expect("package verify pilot accept verify","INVALID");
        expect("package verify pilot accept retire accept","INVALID");
        expect("package verify pilot accept retire package","INVALID");
        expect("package verify pilot accept retire pilot","INVALID");
        expect("package verify pilot accept retire regression","INVALID");
        expect("package verify pilot accept retire restore","INVALID");
        expect("package verify pilot accept retire retire","INVALID");
        expect("package verify pilot accept retire unknown","INVALID");
        expect("package verify pilot accept retire unsafe","INVALID");
        expect("package verify pilot accept retire verify","INVALID");
        System.out.printf("Checks = %d, failures = %d%n", checks, failures);
        if (failures != 0) System.exit(1);
    }
}
