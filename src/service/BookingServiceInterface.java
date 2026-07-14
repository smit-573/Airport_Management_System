package service;

public interface BookingServiceInterface {
    void bookFlight(String userEmail);
    void cancelBookingWithRefund(String userEmail);
}