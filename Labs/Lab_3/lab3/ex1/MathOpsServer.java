import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public final class MathOpsServer {

    private static final String BIND_NAME = "MathOpsService";

    public static void main(String[] args) throws Exception {
        int port = 1099;
        if (args.length >= 1 && !args[0].isBlank()) {
            port = Integer.parseInt(args[0]);
        }

        try {
            LocateRegistry.createRegistry(port);
            System.out.println("[MathOpsServer] RMI registry started on port " + port);
        } catch (Exception alreadyRunning) {
            System.out.println("[MathOpsServer] Using existing registry on port " + port);
        }

        String url = "rmi://localhost:" + port + "/" + BIND_NAME;
        Naming.rebind(url, new MathOpsImpl());
        System.out.println("[MathOpsServer] Bound " + url);
        System.out.println("[MathOpsServer] Ready.");
    }
}
