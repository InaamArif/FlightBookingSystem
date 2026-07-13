package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import java.util.List;

public class ListFlights implements Command {

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        List<Flight> flights = flightBookingSystem.getFlights(); // retreive the list of flights from the booking system
        for (Flight flight : flights) {
            System.out.println(flight.getDetailsShort()); // Iterate through the list of flights and print short details for each flight
        }
        System.out.println(flights.size() + " flight(s)");
    }
}
