import java.rmi.Naming;
import java.util.List;

/**
 * Small headless smoke test for the broker service.
 * Not required for the lab, but useful to quickly validate the server.
 */
public final class BrokerSmokeClient {
    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1";
        int port = 2002;
        if (args.length >= 1 && !args[0].isBlank()) host = args[0];
        if (args.length >= 2 && !args[1].isBlank()) port = Integer.parseInt(args[1]);

        String url = "rmi://" + host + ":" + port + "/FlightBroker";
        BrokerService svc = (BrokerService) Naming.lookup(url);

        System.out.println("[BrokerSmokeClient] Connected: " + url);
        System.out.println("Airlines: " + svc.listAirlines());
        System.out.println("Cities: " + svc.listCities());

        List<TripOption> trips = svc.searchTrips("cairo", "london");
        System.out.println("Trips cairo->london: " + trips.size());
        if (trips.isEmpty()) return;

        TripOption pick = trips.get(0);
        System.out.println("Picking: " + pick);
        Reservation r = svc.reserveTrip(pick.getOptionId(), "SmokeTester");
        System.out.println("Booked: " + r);
        for (Seat s : r.getSeats()) {
            System.out.println("  - " + s);
        }
    }
}
