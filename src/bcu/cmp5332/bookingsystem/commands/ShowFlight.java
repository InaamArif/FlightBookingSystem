package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class ShowFlight implements Command {
    private final int flightId;
    
    public ShowFlight(int flightId) {
        this.flightId = flightId;
    }
    
    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        String flightDetails = flightBookingSystem.getFlightDetails(flightId); //retrieves the flights details using its id
        System.out.println(flightDetails);//prints the flights details
    }
} 