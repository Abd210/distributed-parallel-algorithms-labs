import java.io.Serializable;

public final class FlightLeg implements Serializable {
    private final String flightId;
    private final String airlineCode;
    private final String from;
    private final String to;
    private final String depart;
    private final int price;
    private final int seatsRemaining;

    public FlightLeg(String flightId, String airlineCode, String from, String to, String depart, int price, int seatsRemaining) {
        this.flightId = flightId;
        this.airlineCode = airlineCode;
        this.from = from;
        this.to = to;
        this.depart = depart;
        this.price = price;
        this.seatsRemaining = seatsRemaining;
    }

    public String getFlightId() {
        return flightId;
    }

    public String getAirlineCode() {
        return airlineCode;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getDepart() {
        return depart;
    }

    public int getPrice() {
        return price;
    }

    public int getSeatsRemaining() {
        return seatsRemaining;
    }

    @Override
    public String toString() {
        return airlineCode + " " + flightId + " " + from + "->" + to + " @" + depart + " | $" + price + " | seats=" + seatsRemaining;
    }
}
