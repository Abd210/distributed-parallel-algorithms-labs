import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Reservation implements Serializable {
    private final String reservationId;
    private final String passenger;
    private final String tripOptionId;
    private final List<Seat> seats;

    public Reservation(String reservationId, String passenger, String tripOptionId, List<Seat> seats) {
        this.reservationId = reservationId;
        this.passenger = passenger;
        this.tripOptionId = tripOptionId;
        this.seats = Collections.unmodifiableList(new ArrayList<>(seats));
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getPassenger() {
        return passenger;
    }

    public String getTripOptionId() {
        return tripOptionId;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    @Override
    public String toString() {
        return "Reservation " + reservationId + " (trip=" + tripOptionId + ") seats=" + seats.size();
    }
}
