package service;

import dao.FlightDAO;
import dao.SeatDAO;
import model.Flight;
import java.util.*;

public class FlightService implements FlightServiceInterface{
    // Doubly linked list node
    public static class Node {
        public Flight flight;
        public Node prev, next;
        public Node(Flight f){ this.flight = f; }
    }
boolean IsFlight;

    public boolean isFlight() {
        return IsFlight;
    }

    private Node head, tail;
    private FlightDAO flightDAO = new FlightDAO();
    private SeatDAO seatDAO = new SeatDAO();

    public void loadUpcomingToList() throws Exception {
        List<Flight> dbFlights = flightDAO.getUpcomingFlights();

        // reset linked list
        head = tail = null;

        if (dbFlights == null || dbFlights.isEmpty()) {
            System.out.println("⚠️ No upcoming flights found in database.");
            return;
        }

        for (Flight f : dbFlights) {
            addSorted(f);  // inserts into linked list by time order
        }
    }
    @Override
    public void addFlight(Flight f) throws Exception {
        // You can reuse your existing code for adding a flight
        flightDAO.addFlightReturnId(f);
    }


    // insert sorted by takeoff
    public void addSorted(Flight f) {
        Node n = new Node(f);
        if (head == null) { head = tail = n; return; }
        Node cur = head;
        while (cur != null && cur.flight.getTakeoffTime().isBefore(f.getTakeoffTime())) cur = cur.next;
        if (cur == head) {
            n.next = head; head.prev = n; head = n;
        } else if (cur == null) {
            tail.next = n; n.prev = tail; tail = n;
        } else {
            n.next = cur; n.prev = cur.prev; cur.prev.next = n; cur.prev = n;
        }
    }

    public void printForward() {
        Node cur = head;
        while (cur != null) {
            Flight f = cur.flight;
            System.out.println("ID:" + f.getFlightId() + " " + f.getFlightName() + " " + f.getFromCity() + "->" + f.getToCity() + " at " + f.getTakeoffTime());
            cur = cur.next;
        }
    }
    public void printByDestination(String destCity) {
        if (head == null) {
            System.out.println("⚠️ No flights available.");
            return;
        }
        Node cur = head;
        boolean found = false;
        while (cur != null) {
            Flight f = cur.flight;
            if (f.getToCity().equalsIgnoreCase(destCity.trim())) {
                System.out.println("ID:" + f.getFlightId() + " " + f.getFlightName() + " "
                        + f.getFromCity() + "->" + f.getToCity() + " at " + f.getTakeoffTime());
                found = true;
            }
            cur = cur.next;
        }
        if (!found){
            System.out.println("❌ No flights found for destination: " + destCity);
            this.IsFlight=false;}
        else{
            this.IsFlight=true;
        }

    }


    public List<String> getAvailableSeats(int flightId) throws Exception {
        return seatDAO.getAvailableSeats(flightId);
    }

    public void generateSeatsForFlight(int flightId, int rows, int cols) throws Exception {
        seatDAO.generateSeatsForFlight(flightId, rows, cols);
    }
}
