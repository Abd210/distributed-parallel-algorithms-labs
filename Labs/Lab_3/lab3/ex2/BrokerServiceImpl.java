import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public final class BrokerServiceImpl extends UnicastRemoteObject implements BrokerService {

    private static final String OPTION_SEP = "|";

    private final Map<String, Airline> airlines = new LinkedHashMap<>();
    private final Map<String, FlightState> flights = new LinkedHashMap<>();
    private final List<String> cities;

    public BrokerServiceImpl() throws RemoteException {
        super();
        seedData();
        this.cities = computeCities();
    }

    @Override
    public List<Airline> listAirlines() {
        return new ArrayList<>(airlines.values());
    }

    @Override
    public List<String> listCities() {
        return new ArrayList<>(cities);
    }

    @Override
    public synchronized List<TripOption> searchTrips(String from, String to) {
        String src = norm(from);
        String dst = norm(to);
        List<TripOption> out = new ArrayList<>();

        // direct legs
        for (FlightState f : flights.values()) {
            if (f.seatsRemaining <= 0) continue;
            if (f.from.equals(src) && f.to.equals(dst)) {
                out.add(new TripOption(optionId(f.flightId), List.of(f.toLeg())));
            }
        }

        // one-stop (2 legs)
        for (FlightState a : flights.values()) {
            if (a.seatsRemaining <= 0) continue;
            if (!a.from.equals(src)) continue;
            for (FlightState b : flights.values()) {
                if (b.seatsRemaining <= 0) continue;
                if (!b.to.equals(dst)) continue;
                if (!a.to.equals(b.from)) continue;
                // avoid same flight reused
                if (a.flightId.equals(b.flightId)) continue;
                out.add(new TripOption(optionId(a.flightId, b.flightId), List.of(a.toLeg(), b.toLeg())));
            }
        }

        out.sort(Comparator.comparingInt(TripOption::getTotalPrice));
        if (out.size() > 25) return out.subList(0, 25);
        return out;
    }

    @Override
    public synchronized Reservation reserveTrip(String tripOptionId, String passenger) throws BookingException {
        if (tripOptionId == null || tripOptionId.isBlank()) throw new BookingException("Missing tripOptionId");
        String p = passenger == null ? "" : passenger.trim();
        if (p.isEmpty()) throw new BookingException("Passenger name is required");

        String[] flightIds = tripOptionId.split("\\" + OPTION_SEP);
        List<Seat> seats = new ArrayList<>();

        // validate
        for (String fid : flightIds) {
            FlightState s = flights.get(fid);
            if (s == null) throw new BookingException("Unknown flight: " + fid);
            if (s.seatsRemaining <= 0) throw new BookingException("No seats left on flight: " + fid);
        }

        // book
        for (String fid : flightIds) {
            FlightState s = flights.get(fid);
            s.seatsRemaining--;
            int assigned = s.capacity - s.seatsRemaining;
            seats.add(new Seat(s.airlineCode, s.flightId, p, "S" + assigned));
        }

        String rid = UUID.randomUUID().toString().replace("-", "");
        return new Reservation(rid, p, tripOptionId, seats);
    }

    @Override
    public synchronized void restoreAllSeats() {
        for (FlightState f : flights.values()) {
            f.seatsRemaining = f.capacity;
        }
    }

    private void seedData() {
        airlines.put("AZ", new Airline("AZ", "AzureWings"));
        airlines.put("DP", new Airline("DP", "DeltaParallel Air"));
        airlines.put("RM", new Airline("RM", "RmiJet"));

        // flightId, airline, from, to, depart, price, capacity
        addFlight("AZ101", "AZ", "cairo", "rome", "08:10", 180, 3);
        addFlight("AZ102", "AZ", "rome", "paris", "12:20", 90, 2);
        addFlight("AZ103", "AZ", "paris", "london", "16:00", 80, 2);

        addFlight("DP201", "DP", "cairo", "istanbul", "09:00", 120, 3);
        addFlight("DP202", "DP", "istanbul", "paris", "13:00", 110, 3);
        addFlight("DP203", "DP", "paris", "berlin", "18:30", 95, 2);

        addFlight("RM301", "RM", "cairo", "athens", "07:30", 100, 2);
        addFlight("RM302", "RM", "athens", "rome", "11:15", 85, 2);
        addFlight("RM303", "RM", "rome", "london", "15:10", 130, 2);

        // direct expensive option to compare
        addFlight("DP250", "DP", "cairo", "london", "10:40", 290, 2);
    }

    private void addFlight(String flightId, String airlineCode, String from, String to, String depart, int price, int capacity) {
        flights.put(flightId, new FlightState(flightId, airlineCode, norm(from), norm(to), depart, price, capacity));
    }

    private List<String> computeCities() {
        Set<String> set = new TreeSet<>();
        for (FlightState f : flights.values()) {
            set.add(f.from);
            set.add(f.to);
        }
        return new ArrayList<>(set);
    }

    private static String optionId(String... flightIds) {
        return String.join(OPTION_SEP, flightIds);
    }

    private static String norm(String v) {
        if (v == null) return "";
        return v.trim().toLowerCase(Locale.ROOT);
    }

    private static final class FlightState {
        final String flightId;
        final String airlineCode;
        final String from;
        final String to;
        final String depart;
        final int price;
        final int capacity;
        int seatsRemaining;

        FlightState(String flightId, String airlineCode, String from, String to, String depart, int price, int capacity) {
            this.flightId = flightId;
            this.airlineCode = airlineCode;
            this.from = from;
            this.to = to;
            this.depart = depart;
            this.price = price;
            this.capacity = capacity;
            this.seatsRemaining = capacity;
        }

        FlightLeg toLeg() {
            return new FlightLeg(flightId, airlineCode, from, to, depart, price, seatsRemaining);
        }
    }
}
