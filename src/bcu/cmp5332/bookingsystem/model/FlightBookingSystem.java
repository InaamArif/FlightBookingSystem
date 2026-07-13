package bcu.cmp5332.bookingsystem.model;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.io.IOException;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

public class FlightBookingSystem {

    private List<Flight> flights;
    private List<Customer> customers;
    private List<Booking> bookings;
    private SystemState backupState;

    public FlightBookingSystem() {
        flights = new ArrayList<>();
        customers = new ArrayList<>();
        bookings = new ArrayList<>();
    }

    // Method to get the next available flight ID
    public int getNextFlightId() {
        return flights.size() + 1; // Generates a new ID based on the current number of flights
    }

    // Add this method after getNextFlightId()
    public int getNextCustomerId() {
        return customers.size() + 1; // Generates a new ID based on the current number of customers
    }

    // Add a flight to the system
    public void addFlight(Flight flight) {
        flights.add(flight);
    }

    // Add a customer to the system
    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    // Add a booking to the system
    public void addBooking(Customer customer, Flight flight, LocalDate bookingDate) throws FlightBookingSystemException {
        if (customer == null || flight == null) {
            throw new FlightBookingSystemException("Customer or Flight not found");
        }
        
        try {
            // Create the booking first
            Booking booking = new Booking(customer, flight, bookingDate);
            
            // Add booking to the system's list of bookings
            bookings.add(booking);
            
            // Only print one confirmation message
            System.out.println("Booking added for customer " + customer.getId() + " on flight " + flight.getFlightNumber());
            
        } catch (FlightBookingSystemException e) {
            throw e;
        }
    }

    // Keep this method for backward compatibility but mark as deprecated
    @Deprecated
    public void addBooking(Booking booking) {
        bookings.add(booking);
    }

    // Get a flight by its ID
    public Flight getFlightByID(int flightId) {
        for (Flight flight : flights) {
            if (flight.getId() == flightId) {
                return flight;
            }
        }
        return null; // Flight not found
    }

    // Get a customer by their ID
    public Customer getCustomerByID(int customerId) {
        for (Customer customer : customers) {
            if (customer.getId() == customerId && !customer.isDeleted()) {
                return customer;
            }
        }
        return null; // Customer not found or deleted
    }

    // Get all bookings by a customer ID
    public List<Booking> getBookingsByCustomer(int customerId) {
        List<Booking> customerBookings = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.getCustomer().getId() == customerId) {
                customerBookings.add(booking);
            }
        }
        return customerBookings;
    }

    // Getter for the list of flights (if needed for listing or other purposes)
    public List<Flight> getFlights() {
        List<Flight> activeFlights = new ArrayList<>();
        LocalDate currentDate = getSystemDate();
        
        for (Flight flight : flights) {
            if (!flight.isDeleted() && flight.getDepartureDate().isAfter(currentDate)) {
                activeFlights.add(flight);
            }
        }
        return activeFlights;
    }

    // Getter for the list of customers (if needed for listing or other purposes)
    public List<Customer> getCustomers() {
        List<Customer> activeCustomers = new ArrayList<>();
        for (Customer customer : customers) {
            if (!customer.isDeleted()) {
                activeCustomers.add(customer);
            }
        }
        return activeCustomers;
    }

    // Getter for the list of bookings (if needed for listing or other purposes)
    public List<Booking> getBookings() {
        return bookings;
    }

    // Get the current system date (for creating bookings or other time-dependent actions)
    public LocalDate getSystemDate() {
        return LocalDate.now(); // Return the current date
    }
    
    public List<Customer> getAllCustomers() {
        List<Customer> activeCustomers = new ArrayList<>();
        for (Customer customer : customers) {
            if (!customer.isDeleted()) {
                activeCustomers.add(customer);
            }
        }
        return activeCustomers;
    }

    public List<Customer> getCustomersForFlight(int flightId) {
        Flight flight = getFlightByID(flightId);
        if (flight != null) {
            return flight.getPassengers();
        }
        return new ArrayList<>(); // Return empty list if flight not found
    }

    public void beginTransaction() throws FlightBookingSystemException {
        backupState = new SystemState(this);
    }
    
    public void rollback() {
        if (backupState != null) {
            backupState.restoreState(this);
        }
    }
    
    public void commit() throws FlightBookingSystemException {
        try {
            DataStorage.saveFlights(flights);
            DataStorage.saveCustomers(customers);
            DataStorage.saveBookings(bookings);
            backupState = null;  // Clear backup after successful save
        } catch (FlightBookingSystemException e) {
            rollback();  // Rollback changes if save fails
            throw new FlightBookingSystemException("Failed to save data. Changes rolled back. Error: " + e.getMessage(), e);
        }
    }
    
    // Setter methods for rollback functionality
    public void setFlights(List<Flight> flights) {
        this.flights = new ArrayList<>(flights);
    }
    
    public void setCustomers(List<Customer> customers) {
        this.customers = new ArrayList<>(customers);
    }
    
    public void setBookings(List<Booking> bookings) {
        this.bookings = new ArrayList<>(bookings);
    }

    public void deleteFlight(int flightId) throws FlightBookingSystemException {
        Flight flight = getFlightByID(flightId);
        if (flight == null) {
            throw new FlightBookingSystemException("Flight not found with ID: " + flightId);
        }
        
        // Check if flight has any active bookings
        for (Booking booking : bookings) {
            if (booking.getFlight().getId() == flightId && booking.getStatus() != Booking.Status.CANCELED) {
                throw new FlightBookingSystemException("Cannot delete flight: it has active bookings");
            }
        }
        
        flight.setDeleted(true);
    }

    public void deleteCustomer(int customerId) throws FlightBookingSystemException {
        Customer customer = getCustomerByID(customerId);
        if (customer == null) {
            throw new FlightBookingSystemException("Customer not found with ID: " + customerId);
        }
        
        // Check if customer has any active bookings
        List<Booking> customerBookings = getBookingsByCustomer(customerId);
        for (Booking booking : customerBookings) {
            if (booking.getStatus() == Booking.Status.ACTIVE) {
                booking.cancel(); // Cancel any active bookings
            }
        }
        
        customer.setDeleted(true); // Mark customer as deleted instead of removing from list
    }

    public List<String> getCustomersWithBookings() {
        List<String> customerDetails = new ArrayList<>();
        for (Customer customer : customers) {
            if (!customer.isDeleted()) {
                customerDetails.add(customer.getDetailsWithBookings());
            }
        }
        return customerDetails;
    }

    public String getCustomerDetails(int customerId) throws FlightBookingSystemException {
        Customer customer = getCustomerByID(customerId);
        if (customer == null) {
            throw new FlightBookingSystemException("Customer not found with ID: " + customerId);
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Customer Details:\n");
        sb.append(customer.getDetailsWithBookings());
        return sb.toString();
    }

    public String getFlightDetails(int flightId) throws FlightBookingSystemException {
        Flight flight = getFlightByID(flightId);
        if (flight == null) {
            throw new FlightBookingSystemException("Flight not found with ID: " + flightId);
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Flight Details:\n");
        sb.append(flight.toString()).append("\n");
        sb.append("Passengers:\n");
        
        List<Customer> passengers = flight.getPassengers();
        if (passengers.isEmpty()) {
            sb.append("  No passengers booked");
        } else {
            for (Customer passenger : passengers) {
                sb.append("  - ").append(passenger.getName())
                  .append(" (ID: ").append(passenger.getId()).append(")\n");
            }
        }
        return sb.toString();
    }

    public void editBooking(int bookingId, int newFlightId) throws FlightBookingSystemException {
        // Get the new flight
        Flight newFlight = getFlightByID(newFlightId);
        if (newFlight == null) {
            throw new FlightBookingSystemException("New flight not found with ID: " + newFlightId);
        }

        // Find the booking to edit
        Booking bookingToEdit = null;
        for (Booking booking : bookings) {
            if (booking.getId() == bookingId) {
                bookingToEdit = booking;
                break;
            }
        }

        if (bookingToEdit == null) {
            throw new FlightBookingSystemException("Booking not found with ID: " + bookingId);
        }

        if (bookingToEdit.getStatus() == Booking.Status.CANCELED) {
            throw new FlightBookingSystemException("Cannot edit a canceled booking");
        }

        try {
            // Store old flight for rollback if needed
            Flight oldFlight = bookingToEdit.getFlight();
            
            // Remove passenger from old flight
            oldFlight.removePassenger(bookingToEdit.getCustomer());
            
            // Add to new flight and update booking
            newFlight.addPassenger(bookingToEdit.getCustomer());
            bookingToEdit.setFlight(newFlight);
            
            System.out.println("Booking " + bookingId + " updated to flight " + newFlight.getFlightNumber());
        } catch (FlightBookingSystemException e) {
            throw new FlightBookingSystemException("Failed to edit booking: " + e.getMessage());
        }
    }

}
