package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import java.time.LocalDate;

public class AddFlight implements Command {

    private final int id;
    private final String flightNumber;
    private final String origin;
    private final String destination;
    private final LocalDate departureDate;
    private final int capacity;
    private final double price;

    // Constructor with 7 parameters (including id)
    public AddFlight(int id, String flightNumber, String origin, String destination, LocalDate departureDate, int capacity, double price) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.capacity = capacity;
        this.price = price;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) {
        // Create new flight object with the provided data and generated ID
        Flight flight = new Flight(id, flightNumber, origin, destination, departureDate, capacity, price);
        
        // Add the flight to the booking system
        flightBookingSystem.addFlight(flight);
        System.out.println("Flight added: " + flight);
    }
}

