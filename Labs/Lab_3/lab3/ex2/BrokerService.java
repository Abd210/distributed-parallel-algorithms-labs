import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface BrokerService extends Remote {
    List<Airline> listAirlines() throws RemoteException;
    List<String> listCities() throws RemoteException;

    List<TripOption> searchTrips(String from, String to) throws RemoteException;

    Reservation reserveTrip(String tripOptionId, String passenger) throws RemoteException, BookingException;

    /** Resets demo data on the server (restores all seats to full capacity). */
    void restoreAllSeats() throws RemoteException;
}
