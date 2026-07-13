package bcu.cmp5332.bookingsystem.main;

import bcu.cmp5332.bookingsystem.commands.*;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Booking;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.List;

public class CommandParser {

    public static Command parse(String line, FlightBookingSystem flightBookingSystem) throws IOException, FlightBookingSystemException {
        try {
            String[] parts = line.split(" ");
            String cmd = parts[0];

            if (cmd.equals("addflight")) {
                return handleAddFlight(flightBookingSystem);
            } else if (cmd.equals("addcustomer")) {
                return handleAddCustomer();
            } else if (cmd.equals("loadgui")) {
                return new LoadGUI();
            } else if (cmd.equals("listflights")) {
                return new ListFlights();
            } else if (cmd.equals("listcustomers")) {
                return new ListCustomers();
            } else if (cmd.equals("help")) {
                return new Help();
            } else if (cmd.equals("addbooking") && parts.length == 3) {
                return handleAddBooking(flightBookingSystem, parts[1], parts[2]);
            } else if (cmd.equals("cancelbooking") && parts.length == 3) {  // Change to expect 3 parts (customerId and bookingId)
                return handleCancelBooking(flightBookingSystem, parts[1], parts[2]);
            } else if (cmd.equals("showcustomer") && parts.length == 2) {
                return new ShowCustomer(Integer.parseInt(parts[1]));
            } else if (cmd.equals("showflight") && parts.length == 2) {
                return new ShowFlight(Integer.parseInt(parts[1]));
            } else if (cmd.equals("editbooking") && parts.length == 3) {
                return new EditBooking(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            } else {
                System.out.println("Invalid command.");
                return null;  // Return null for unrecognized commands
            }
        } catch (FlightBookingSystemException ex) {
            System.out.println("Error: " + ex.getMessage());
        } catch (NumberFormatException ex) {
            System.out.println("Invalid number format: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("Input error: " + ex.getMessage());
        }
        return null;
    }

    private static Command handleAddFlight(FlightBookingSystem flightBookingSystem) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("Flight Number: ");
        String flightNumber = reader.readLine();
        
        System.out.print("Origin: ");
        String origin = reader.readLine();
        
        System.out.print("Destination: ");
        String destination = reader.readLine();

        // Prompt for departure date in the format "YYYY-MM-DD"
        System.out.print("Departure Date (YYYY-MM-DD): ");
        String departureDateStr = reader.readLine();
        LocalDate departureDate = LocalDate.parse(departureDateStr); // Convert string to LocalDate
        
        // Prompt for capacity
        System.out.print("Capacity: ");
        int capacity = Integer.parseInt(reader.readLine()); // Parse as an integer
        
        // Prompt for price
        System.out.print("Price: ");
        double price = Double.parseDouble(reader.readLine()); // Parse as a double

        // Get the next available flight ID
        int nextFlightId = flightBookingSystem.getNextFlightId();

        // Create and return the AddFlight command with all necessary parameters
        return new AddFlight(nextFlightId, flightNumber, origin, destination, departureDate, capacity, price);
    }

    private static Command handleAddCustomer() throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("Name: ");
        String name = reader.readLine();
        System.out.print("Phone: ");
        String phone = reader.readLine();
        System.out.print("Email: ");
        String email = reader.readLine();
        return new AddCustomer(name, phone, email);
    }

    private static Command handleAddBooking(FlightBookingSystem flightBookingSystem, String customerIdStr, String flightIdStr) throws FlightBookingSystemException, IOException {
        int customerId = Integer.parseInt(customerIdStr);
        int flightId = Integer.parseInt(flightIdStr);
        
        // Only validate that customer and flight exist
        Customer customer = flightBookingSystem.getCustomerByID(customerId);
        Flight flight = flightBookingSystem.getFlightByID(flightId);
        
        if (customer == null || flight == null) {
            throw new FlightBookingSystemException("Customer or flight not found.");
        }
        
        // Return the command without creating the booking here
        return new AddBooking(customerId, flightId);
    }

    private static Command handleCancelBooking(FlightBookingSystem flightBookingSystem, String customerIdStr, String bookingIdStr) throws FlightBookingSystemException, IOException {
        int customerId = Integer.parseInt(customerIdStr);
        int bookingId = Integer.parseInt(bookingIdStr);

        // Get bookings for customer
        List<Booking> customerBookings = flightBookingSystem.getBookingsByCustomer(customerId);
        if (customerBookings.isEmpty()) {
            throw new FlightBookingSystemException("No bookings found for this customer.");
        }

        // Find the booking with the specified bookingId
        Booking bookingToCancel = null;
        for (Booking booking : customerBookings) {
            if (booking.getId() == bookingId) {
                bookingToCancel = booking;
                break;
            }
        }

        if (bookingToCancel == null) {
            throw new FlightBookingSystemException("Booking not found with the specified ID.");
        }

        bookingToCancel.cancel();
        System.out.println("Booking with ID " + bookingToCancel.getId() + " has been cancelled.");
        return null;
    }
}
