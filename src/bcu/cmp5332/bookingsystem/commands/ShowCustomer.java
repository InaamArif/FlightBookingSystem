package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

public class ShowCustomer implements Command {
    private final int customerId;
    
    public ShowCustomer(int customerId) {
        this.customerId = customerId; // displays the customer id
    }
    
    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        String customerDetails = flightBookingSystem.getCustomerDetails(customerId); //retrieves the customer details using their id
        System.out.println(customerDetails); //prints their details
    }
} 