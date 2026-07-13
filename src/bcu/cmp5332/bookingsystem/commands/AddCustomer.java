package bcu.cmp5332.bookingsystem.commands;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.model.Customer;

public class AddCustomer implements Command {

    private final String name;
    private final String phone;
    private final String email;


    public AddCustomer(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    @Override
    public void execute(FlightBookingSystem flightBookingSystem) throws FlightBookingSystemException {
        // Get the max ID and increment by 1 for the new customer
        int maxId = 0;
        for (Customer customer : flightBookingSystem.getCustomers()) {
            if (customer.getId() > maxId) {
                maxId = customer.getId();
            }
        }
        
        Customer customer = new Customer(maxId + 1, name, phone, email);
        flightBookingSystem.addCustomer(customer);
        System.out.println("Customer #" + customer.getId() + " added.");
    }
}
