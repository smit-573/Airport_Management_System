package model;
import java.time.LocalDateTime;
public class Flight {
    private int flightId;
    private String flightName, fromCity, toCity;
    private LocalDateTime takeoffTime, landingTime;
    private double price;
    private int maxSeats, bookedSeats, gatewayNo;
    // getters/setters
    public int getFlightId() {
        return flightId;
    }
    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }
    public String getFlightName() {
        return flightName;
    }
    public void setFlightName(String flightName) {
        this.flightName = flightName;
    }
    public String getFromCity() {
        return fromCity;
    }
    public void setFromCity(String fromCity) {
        this.fromCity = fromCity;
    }
    public String getToCity() {
        return toCity;
    }
    public void setToCity(String toCity) {
        this.toCity = toCity;
    }
    public LocalDateTime getTakeoffTime() {
        return takeoffTime;
    }
    public void setTakeoffTime(LocalDateTime takeoffTime) {
        this.takeoffTime = takeoffTime;
    }
    public LocalDateTime getLandingTime() {
        return landingTime;
    }
    public void setLandingTime(LocalDateTime landingTime) {
        this.landingTime = landingTime;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public int getMaxSeats() {
        return maxSeats;
    }
    public void setMaxSeats(int maxSeats) {
        this.maxSeats = maxSeats;
    }
    public int getBookedSeats() {
        return bookedSeats;
    }
    public void setBookedSeats(int bookedSeats) {
        this.bookedSeats = bookedSeats;
    }
    public int getGatewayNo() {
        return gatewayNo;
    }
    public void setGatewayNo(int gatewayNo) {
        this.gatewayNo = gatewayNo;
    }
}

