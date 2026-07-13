package bcu.cmp5332.bookingsystem.main;

import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.model.*;
import bcu.cmp5332.bookingsystem.model.DataStorage;
import java.io.*;
import java.util.List;

public class Main {

    public static void main(String[] args) throws IOException, FlightBookingSystemException {

        // Create a new FlightBookingSystem instance
        FlightBookingSystem fbs = new FlightBookingSystem();
        
        // Load customers from file
        List<Customer> customers = DataStorage.loadCustomers();
        for (Customer customer : customers) {
            fbs.addCustomer(customer);  // Add each loaded flight to the booking system
        }
        
        // Load flights from file using the loaded customers
        List<Flight> flights = DataStorage.loadFlights(customers);  // Pass customers list to load flights
        for (Flight flight : flights) {
            fbs.addFlight(flight);  // Add each loaded flight to the booking system
        }
        
        // Load bookings from file
        List<Booking> bookings = DataStorage.loadBookings(customers, flights);
        for (Booking booking : bookings) {
            fbs.addBooking(booking);  // Add each loaded booking to the system
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Flight Booking System");
        System.out.println("Enter 'help' to see a list of available commands.");
        
        while (true) {
            System.out.print("> ");
            String line = br.readLine();
            if (line.equals("exit")) {
                break;
            }

            try {
                // Parse and execute commands
                Command command = CommandParser.parse(line, fbs);

                if (command != null) {
                    command.execute(fbs);
                }
            } catch (FlightBookingSystemException ex) {
                System.out.println(ex.getMessage());
            }
        }

        // Save the data back to the text files before exiting
        DataStorage.saveFlights(fbs.getFlights());
        DataStorage.saveCustomers(fbs.getCustomers());
        DataStorage.saveBookings(fbs.getBookings());

        System.exit(0);
    }
}
