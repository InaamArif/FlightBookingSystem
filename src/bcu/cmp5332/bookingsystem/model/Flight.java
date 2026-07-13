package bcu.cmp5332.bookingsystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

public class Flight {

    private int id;
    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDate departureDate;
    private int capacity;
    private double price;
    private List<Customer> passengers;  // List to hold passengers
    private Map<Customer, Integer> bookingsPerCustomer; // Track bookings per customer
    private boolean deleted = false;

    // Constructor with capacity and price
    public Flight(int id, String flightNumber, String origin, String destination, LocalDate departureDate, int capacity, double price) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.capacity = capacity;
        this.price = price;
        this.passengers = new ArrayList<>();  // Initialize the passengers list
        this.bookingsPerCustomer = new HashMap<>();
        this.deleted = false;
    }

    // Getter and Setter methods for capacity, price, etc.
    public int getId() {
        return id;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getPrice() {
        return price;
    }

    public List<Customer> getPassengers() {
        return passengers; 
    }

    // Method to add a passenger to the flight
    public void addPassenger(Customer customer) throws FlightBookingSystemException {
        // Check total bookings first
        int totalBookings = 0;
        for (Integer count : bookingsPerCustomer.values()) {
            totalBookings += count;
        }
        
        if (totalBookings >= capacity) {
            throw new FlightBookingSystemException("Flight " + flightNumber + 
                " is at full capacity (" + capacity + " bookings)");
        }
        
        // Get current bookings for this customer
        int currentBookings = bookingsPerCustomer.getOrDefault(customer, 0);
        
        // Update bookings count - allow multiple bookings
        bookingsPerCustomer.put(customer, currentBookings + 1);
        
        // Add to passengers list if not already there - we keep this for passenger tracking
        if (!passengers.contains(customer)) {
            passengers.add(customer);
        }
    }
    
    public void removePassenger(Customer customer) {
        int currentBookings = bookingsPerCustomer.getOrDefault(customer, 0);
        if (currentBookings > 0) {
            bookingsPerCustomer.put(customer, currentBookings - 1);
            if (currentBookings - 1 == 0) {
                bookingsPerCustomer.remove(customer);
                passengers.remove(customer);
            }
            int totalBookings = 0;
            for (Integer count : bookingsPerCustomer.values()) {
                totalBookings += count;
            }
            System.out.println("Removed booking for " + customer.getName() + " from flight " + this.flightNumber + 
                " (Current bookings: " + totalBookings + "/" + capacity + ")");
        }
    }

    // Method to return a brief flight details summary
    public String getDetailsShort() {
        return "Flight " + flightNumber + " from " + origin + " to " + destination + 
               " on " + departureDate + " with " + capacity + " seats, Price: $" + price;
    }

    // Override toString to provide a readable string representation of the flight
    @Override
    public String toString() {
        return "Flight ID: " + id + ", Flight Number: " + flightNumber + ", Origin: " + origin +
               ", Destination: " + destination + ", Departure Date: " + departureDate +
               ", Capacity: " + capacity + ", Price: $" + price;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public double calculateDynamicPrice(LocalDate bookingDate) {
        // Base price is the original price
        double dynamicPrice = this.price;
        
        // Calculate days until departure
        long daysUntilDeparture = bookingDate.until(departureDate).getDays();
        
        // Calculate remaining capacity percentage
        int remainingSeats = capacity - passengers.size();
        double remainingCapacityPercent = (double) remainingSeats / capacity;
        
        // Price increases as departure date approaches
        if (daysUntilDeparture <= 7) {
            dynamicPrice *= 1.5; // 50% increase for last week
        } else if (daysUntilDeparture <= 14) {
            dynamicPrice *= 1.3; // 30% increase for last two weeks
        } else if (daysUntilDeparture <= 30) {
            dynamicPrice *= 1.1; // 10% increase for last month
        }
        
        // Price increases as seats fill up
        if (remainingCapacityPercent <= 0.2) {
            dynamicPrice *= 1.4; // 40% increase when less than 20% seats remaining
        } else if (remainingCapacityPercent <= 0.4) {
            dynamicPrice *= 1.2; // 20% increase when less than 40% seats remaining
        }
        
        return Math.round(dynamicPrice * 100.0) / 100.0; // Round to 2 decimal places
    }

    public boolean isAtCapacity() {
        int totalBookings = 0;
        for (Integer count : bookingsPerCustomer.values()) {
            totalBookings += count;
        }
        return totalBookings >= capacity;
    }

    public Map<Customer, Integer> getBookingsPerCustomer() {
        return bookingsPerCustomer;
    }
}
