package bcu.cmp5332.bookingsystem.model;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import java.util.ArrayList;
import java.util.List;

public class Customer {
    private static int idCounter = 1;
    private final int id;
    private String name;
    private String phoneNumber;
    private String email;  // New email property
    private List<Booking> bookings;
    private boolean deleted = false;

    public Customer(int id, String name, String phoneNumber, String email) {
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.bookings = new ArrayList<>();
    }

    // Getters and setters for all properties
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void addBooking(Booking booking) {
        if (!bookings.contains(booking)) {
            bookings.add(booking);
        }
    }

    public void removeBooking(Booking booking) {
        bookings.remove(booking);
    }

    @Override
    public String toString() {
        return "Customer{id=" + id + ", name='" + name + "', phoneNumber='" + phoneNumber + "', email='" + email + "'}";
    }
    
    public String getDetailsShort() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(name)
          .append(", Phone: ").append(phoneNumber)
          .append(", Email: ").append(email);
        
        if (!bookings.isEmpty()) {
            sb.append("\nBookings:");
            for (Booking booking : bookings) {
                if (booking.getStatus() == Booking.Status.ACTIVE) {
                    Flight flight = booking.getFlight();
                    sb.append("\n  - Flight ").append(flight.getFlightNumber())
                      .append(" (").append(flight.getOrigin())
                      .append(" -> ").append(flight.getDestination())
                      .append(") on ").append(flight.getDepartureDate())
                      .append(", Price: £").append(String.format("%.2f", booking.getTotalPrice()));
                }
            }
        } else {
            sb.append("\nNo bookings");
        }
        return sb.toString();
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public String getDetailsWithBookings() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(name)
          .append(", Phone: ").append(phoneNumber)
          .append(", Email: ").append(email);
        
        if (!bookings.isEmpty()) {
            sb.append("\n  Bookings:");
            for (Booking booking : bookings) {
                Flight flight = booking.getFlight();
                sb.append("\n    - Flight ").append(flight.getFlightNumber())
                  .append(" (").append(flight.getOrigin())
                  .append(" -> ").append(flight.getDestination())
                  .append(") on ").append(flight.getDepartureDate())
                  .append(", Status: ").append(booking.getStatus())
                  .append(", Price: £").append(String.format("%.2f", booking.getTotalPrice()));
            }
        } else {
            sb.append("\n  No bookings");
        }
        return sb.toString();
    }
}
