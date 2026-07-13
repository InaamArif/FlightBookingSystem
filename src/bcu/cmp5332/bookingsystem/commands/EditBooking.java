package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class EditBooking implements Command {
    private final int bookingId;
    private final int newFlightId;
    
    public EditBooking(int bookingId, int newFlightId) {
        this.bookingId = bookingId; //booking ID to be edited
        this.newFlightId = newFlightId; //flight ID to be edited
    }
    
    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        flightBookingSystem.editBooking(bookingId, newFlightId);
    }
} 