import java.rmi.Naming;

public final class MathOpsClient {
    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1";
        int port = 1099;
        if (args.length >= 1 && !args[0].isBlank()) host = args[0];
        if (args.length >= 2 && !args[1].isBlank()) port = Integer.parseInt(args[1]);

        String url = "rmi://" + host + ":" + port + "/MathOpsService";
        MathOps svc = (MathOps) Naming.lookup(url);

        System.out.println("=== RMI MathOps Demo ===");
        System.out.println("Service: " + url);
        System.out.println();

        run(svc, "add", 12, 3);
        run(svc, "mul", 12, 3);
        run(svc, "div", 12, 3);

        System.out.println();
        try {
            run(svc, "div", 10, 0);
        } catch (ArithmeticException ae) {
            System.out.println("Expected error: " + ae.getMessage());
        }
    }

    private static void run(MathOps svc, String op, double a, double b) throws Exception {
        double out = svc.compute(op, a, b);
        System.out.printf("%s(%.2f, %.2f) = %.4f%n", op, a, b, out);
    }
}
