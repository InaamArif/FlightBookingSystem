package bcu.cmp5332.bookingsystem.model;

import java.time.LocalDate;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

public class Booking {

    private static int nextId = 1; // Static variable to generate unique IDs
    private int id; // Unique ID for each booking
    private Customer customer;
    private Flight flight;
    private LocalDate bookingDate;
    private Status status;
    private static final double CANCELLATION_FEE = 50.0;
    private static final double REBOOKING_FEE = 75.0;
    private double totalPrice;
    private double additionalFees;
    private double bookingPrice;

    // Enum to track booking status
    public enum Status {
        ACTIVE,
        CANCELED
    }

    // Constructor to create a new booking
    public Booking(Customer customer, Flight flight, LocalDate bookingDate) throws FlightBookingSystemException {
        this.id = nextId++;
        this.customer = customer;
        this.flight = flight;
        this.bookingDate = bookingDate;
        this.status = Status.ACTIVE;
        this.bookingPrice = flight.calculateDynamicPrice(bookingDate);
        this.totalPrice = this.bookingPrice;
        this.additionalFees = 0.0;

        try {
            flight.addPassenger(customer);
            customer.addBooking(this);
        } catch (FlightBookingSystemException e) {
            throw e;
        }
    }

    // Getter for booking ID
    public int getId() {
        return id;
    }

    // Method to cancel the booking
    public void cancel() {
        if (this.status == Status.CANCELED) {
            System.out.println("Booking is already canceled.");
            return;
        }

        // Set the status to canceled
        this.status = Status.CANCELED;
        this.additionalFees += CANCELLATION_FEE;
        this.totalPrice += CANCELLATION_FEE;

        // Remove the passenger from the flight (this will update the passenger count)
        flight.removePassenger(customer);

        System.out.println("Booking for customer " + customer.getId() + " on flight " + flight.getId() + " has been canceled.");
        System.out.println("Updated passenger count for flight " + flight.getId() + ": " + flight.getPassengers().size());
    }
    
    // Getter for booking status
    public Status getStatus() {
        return status;
    }

    // Getter for the customer associated with this booking
    public Customer getCustomer() {
        return customer;
    }

    // Getter for the flight associated with this booking
    public Flight getFlight() {
        return flight;
    }

    // Getter for the booking date
    public LocalDate getBookingDate() {
        return bookingDate;
    }

    // Method to get a short description of the booking
    public String getDetailsShort() {
        return "Booking for Flight #" + flight.getId() + " - " + flight.getFlightNumber() 
            + " from " + flight.getOrigin() + " to " + flight.getDestination() 
            + " on " + flight.getDepartureDate() + " Status: " + status;
    }

    public void rebook(Flight newFlight) throws FlightBookingSystemException {
        if (this.status == Status.CANCELED) {
            throw new FlightBookingSystemException("Cannot rebook a canceled booking");
        }

        Flight oldFlight = this.flight;
        oldFlight.removePassenger(customer);
        
        try {
            newFlight.addPassenger(customer);
            this.flight = newFlight;
            this.bookingPrice = newFlight.calculateDynamicPrice(LocalDate.now());
            this.additionalFees += REBOOKING_FEE;
            this.totalPrice = this.bookingPrice + this.additionalFees;
        } catch (FlightBookingSystemException e) {
            oldFlight.addPassenger(customer);
            this.flight = oldFlight;
            throw new FlightBookingSystemException("Rebooking failed: " + e.getMessage());
        }
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public double getAdditionalFees() {
        return additionalFees;
    }

    public double getBookingPrice() {
        return bookingPrice;
    }

    public void setFlight(Flight flight) throws FlightBookingSystemException {
        if (flight == null) {
            throw new FlightBookingSystemException("Flight cannot be null");
        }
        
        // Remove from old flight's passenger list if there is an old flight
        if (this.flight != null) {
            this.flight.removePassenger(customer);
        }
        
        // Set the new flight
        this.flight = flight;
        
        // Add to new flight's passenger list
        flight.addPassenger(customer);
    }
}
