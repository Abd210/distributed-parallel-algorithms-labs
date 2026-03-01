error id: file:///C:/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_3/lab3/ex2/BrokerClientGUI.java:_empty_/BrokerService#restoreAllSeats#
file:///C:/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_3/lab3/ex2/BrokerClientGUI.java
empty definition using pc, found symbol in pc: _empty_/BrokerService#restoreAllSeats#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 5364
uri: file:///C:/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_3/lab3/ex2/BrokerClientGUI.java
text:
```scala
import javax.swing.*;
import java.awt.*;
import java.rmi.Naming;
import java.util.List;

public final class BrokerClientGUI {

    private final DefaultListModel<TripOption> tripModel = new DefaultListModel<>();
    private final DefaultListModel<String> itineraryModel = new DefaultListModel<>();

    private final JTextField fromField = new JTextField("cairo", 10);
    private final JTextField toField = new JTextField("london", 10);
    private final JTextField passengerField = new JTextField("Abd", 12);
    private final JLabel status = new JLabel(" ");

    private BrokerService svc;

    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 2002;
        if (args.length >= 1 && !args[0].isBlank()) host = args[0];
        if (args.length >= 2 && !args[1].isBlank()) port = Integer.parseInt(args[1]);

        String url = "rmi://" + host + ":" + port + "/FlightBroker";
        SwingUtilities.invokeLater(() -> new BrokerClientGUI().start(url));
    }

    private void start(String url) {
        JFrame frame = new JFrame("Aerial Flights Broker (RMI GUI)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(980, 560);
        frame.setLocationRelativeTo(null);

        // top controls
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("From:"));
        top.add(fromField);
        top.add(new JLabel("To:"));
        top.add(toField);
        top.add(new JLabel("Passenger:"));
        top.add(passengerField);

        JButton connectBtn = new JButton("Connect");
        JButton searchBtn = new JButton("Search trips");
        JButton reserveBtn = new JButton("Reserve selected trip");
        JButton restoreBtn = new JButton("Restore seats");

        top.add(connectBtn);
        top.add(searchBtn);
        top.add(reserveBtn);
        top.add(restoreBtn);

        // center lists
        JList<TripOption> trips = new JList<>(tripModel);
        trips.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tripsPane = new JScrollPane(trips);
        tripsPane.setBorder(BorderFactory.createTitledBorder("Trip options (may include multiple airlines)"));

        JList<String> itinerary = new JList<>(itineraryModel);
        JScrollPane itinPane = new JScrollPane(itinerary);
        itinPane.setBorder(BorderFactory.createTitledBorder("Booked itinerary"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tripsPane, itinPane);
        split.setResizeWeight(0.65);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(status, BorderLayout.CENTER);

        frame.getContentPane().setLayout(new BorderLayout());
        frame.getContentPane().add(top, BorderLayout.NORTH);
        frame.getContentPane().add(split, BorderLayout.CENTER);
        frame.getContentPane().add(bottom, BorderLayout.SOUTH);

        connectBtn.addActionListener(e -> connect(url));
        searchBtn.addActionListener(e -> search());
        reserveBtn.addActionListener(e -> reserve(trips.getSelectedValue()));
        restoreBtn.addActionListener(e -> restoreSeats());

        frame.setVisible(true);
        connect(url);
    }

    private void connect(String url) {
        try {
            svc = (BrokerService) Naming.lookup(url);
            List<Airline> airlines = svc.listAirlines();
            setStatus("Connected to broker. Airlines=" + airlines.size() + " url=" + url);
        } catch (Exception ex) {
            svc = null;
            tripModel.clear();
            setStatus("Connect failed: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void search() {
        if (svc == null) {
            setStatus("Not connected.");
            return;
        }
        try {
            List<TripOption> trips = svc.searchTrips(fromField.getText(), toField.getText());
            tripModel.clear();
            for (TripOption t : trips) tripModel.addElement(t);
            setStatus("Found " + trips.size() + " option(s). Select one and reserve.");
        } catch (Exception ex) {
            setStatus("Search failed: " + ex);
        }
    }

    private void reserve(TripOption selected) {
        if (svc == null) {
            setStatus("Not connected.");
            return;
        }
        if (selected == null) {
            setStatus("Select a trip option first.");
            return;
        }
        try {
            Reservation r = svc.reserveTrip(selected.getOptionId(), passengerField.getText());
            itineraryModel.addElement(r.toString());
            for (Seat s : r.getSeats()) itineraryModel.addElement("  - " + s);
            setStatus("Booked: " + r.getReservationId() + " seats=" + r.getSeats().size());
            // refresh results so seat counts change
            search();
        } catch (BookingException be) {
            setStatus("Booking failed: " + be.getMessage());
        } catch (Exception ex) {
            setStatus("Booking error: " + ex);
        }
    }

    private void restoreSeats() {
        if (svc == null) {
            setStatus("Not connected.");
            return;
        }
        try {
            svc.@@restoreAllSeats();
            setStatus("Seats restored on server.");
            search();
        } catch (Exception ex) {
            setStatus("Restore failed: " + ex);
        }
    }

    private void setStatus(String msg) {
        status.setText(" " + msg);
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/BrokerService#restoreAllSeats#