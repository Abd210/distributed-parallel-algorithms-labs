import java.rmi.Naming;
import java.rmi.ServerException;
import java.rmi.registry.LocateRegistry;
import java.rmi.UnmarshalException;

public final class BrokerServer {

    private static final String BIND_NAME = "FlightBroker";
    private static final int DEFAULT_PORT = 2002;

    public static void main(String[] args) throws Exception {
        int port = DEFAULT_PORT;
        if (args.length >= 1 && !args[0].isBlank()) {
            port = Integer.parseInt(args[0]);
        }

        try {
            LocateRegistry.createRegistry(port);
            System.out.println("[BrokerServer] RMI registry started on port " + port);
        } catch (Exception alreadyRunning) {
            System.out.println("[BrokerServer] Using existing registry on port " + port);
        }

        String url = "rmi://localhost:" + port + "/" + BIND_NAME;
        try {
            Naming.rebind(url, new BrokerServiceImpl());
            System.out.println("[BrokerServer] Bound " + url);
            System.out.println("[BrokerServer] Ready.");
        } catch (ServerException se) {
            Throwable c = se.getCause();
            if (c instanceof UnmarshalException && c.getCause() instanceof ClassNotFoundException) {
                System.out.println("[BrokerServer] ERROR: An external rmiregistry is already running on port " + port);
                System.out.println("[BrokerServer] but it cannot load this project's interfaces (BrokerService)." );
                System.out.println("[BrokerServer] Fix: stop the old rmiregistry, or start this server on a new port:");
                System.out.println("[BrokerServer]   java BrokerServer " + DEFAULT_PORT);
                System.out.println("[BrokerServer]   java BrokerClientGUI 127.0.0.1 " + DEFAULT_PORT);
                return;
            }
            throw se;
        }
    }
}
