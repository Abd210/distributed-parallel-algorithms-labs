import java.io.Serializable;

public final class Seat implements Serializable {
    private final String airlineCode;
    private final String flightId;
    private final String passenger;
    private final String seatLabel;

    public Seat(String airlineCode, String flightId, String passenger, String seatLabel) {
        this.airlineCode = airlineCode;
        this.flightId = flightId;
        this.passenger = passenger;
        this.seatLabel = seatLabel;
    }

    public String getAirlineCode() {
        return airlineCode;
    }

    public String getFlightId() {
        return flightId;
    }

    public String getPassenger() {
        return passenger;
    }

    public String getSeatLabel() {
        return seatLabel;
    }

    @Override
    public String toString() {
        return airlineCode + " " + flightId + " seat=" + seatLabel + " passenger='" + passenger + "'";
    }
}
