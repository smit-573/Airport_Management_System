package service;

import model.Flight;
import java.util.List;

public interface FlightServiceInterface {
    void loadUpcomingToList() throws Exception;
    void addFlight(Flight f) throws Exception;
    List<String> getAvailableSeats(int flightId) throws Exception;
}