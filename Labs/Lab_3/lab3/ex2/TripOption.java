import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TripOption implements Serializable {
    private final String optionId;
    private final List<FlightLeg> legs;
    private final int totalPrice;

    public TripOption(String optionId, List<FlightLeg> legs) {
        this.optionId = optionId;
        this.legs = Collections.unmodifiableList(new ArrayList<>(legs));
        int sum = 0;
        for (FlightLeg l : legs) sum += l.getPrice();
        this.totalPrice = sum;
    }

    public String getOptionId() {
        return optionId;
    }

    public List<FlightLeg> getLegs() {
        return legs;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public int getSeatsLeft() {
        int min = Integer.MAX_VALUE;
        for (FlightLeg l : legs) {
            min = Math.min(min, l.getSeatsRemaining());
        }
        return min == Integer.MAX_VALUE ? 0 : min;
    }

    @Override
    public String toString() {
        int seatsLeft = getSeatsLeft();
        if (legs.size() == 1) {
            FlightLeg l = legs.get(0);
            return "[" + optionId + "] DIRECT " + l.getFrom() + "->" + l.getTo() + " | $" + totalPrice + " | seatsLeft=" + seatsLeft + " | " + l.getAirlineCode();
        }
        FlightLeg first = legs.get(0);
        FlightLeg last = legs.get(legs.size() - 1);
        return "[" + optionId + "] " + legs.size() + "-LEG " + first.getFrom() + "->" + last.getTo() + " | $" + totalPrice + " | seatsLeft=" + seatsLeft + " | multi-airline=" + hasMultipleAirlines();
    }

    private boolean hasMultipleAirlines() {
        String a = null;
        for (FlightLeg l : legs) {
            if (a == null) a = l.getAirlineCode();
            else if (!a.equals(l.getAirlineCode())) return true;
        }
        return false;
    }
}
