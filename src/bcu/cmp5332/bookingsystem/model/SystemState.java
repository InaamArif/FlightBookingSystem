package bcu.cmp5332.bookingsystem.model;

import java.util.ArrayList;
import java.util.List;

public class SystemState {
    private List<Flight> flights;
    private List<Customer> customers;
    private List<Booking> bookings;
    
    public SystemState(FlightBookingSystem fbs) {
        // Create deep copies of all lists
        this.flights = new ArrayList<>(fbs.getFlights());
        this.customers = new ArrayList<>(fbs.getCustomers());
        this.bookings = new ArrayList<>(fbs.getBookings());
    }
    
    public void restoreState(FlightBookingSystem fbs) {
        fbs.setFlights(flights);
        fbs.setCustomers(customers);
        fbs.setBookings(bookings);
    }
} 