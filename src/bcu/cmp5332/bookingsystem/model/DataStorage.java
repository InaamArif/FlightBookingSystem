package bcu.cmp5332.bookingsystem.model;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class DataStorage {

    private static final String FLIGHT_FILE = "flights.txt";
    private static final String CUSTOMER_FILE = "customers.txt";
    private static final String BOOKING_FILE = "bookings.txt";

    // Load flights from the file
    public static List<Flight> loadFlights(List<Customer> customers) throws FlightBookingSystemException {
        List<Flight> flights = new ArrayList<>();
        File flightFile = new File(FLIGHT_FILE);
        if (!flightFile.exists()) {
            return flights; // Return empty list if file is not found
        }

        try (BufferedReader br = new BufferedReader(new FileReader(FLIGHT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                Flight flight = parseFlight(line, customers);
                flights.add(flight);
            }
        } catch (IOException e) {
            throw new FlightBookingSystemException("Error loading flights: " + e.getMessage(), e);
        }
        return flights;
    }

    // Load customers from the file
    public static List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        File customerFile = new File(CUSTOMER_FILE);
        if (!customerFile.exists()) {
            System.out.println("Customer data file not found, no customers to load.");
            return customers;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(CUSTOMER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                Customer customer = parseCustomer(line);
                customers.add(customer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return customers;
    }

    // Load bookings from the file
    public static List<Booking> loadBookings(List<Customer> customers, List<Flight> flights) throws FlightBookingSystemException {
        List<Booking> bookings = new ArrayList<>();
        File bookingFile = new File(BOOKING_FILE);
        if (!bookingFile.exists()) {
            return bookings;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(BOOKING_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                Booking booking = parseBooking(line, customers, flights);
                if (booking != null) {  // Only add valid bookings
                    bookings.add(booking);
                }
            }
        } catch (IOException e) {
            throw new FlightBookingSystemException("Error loading bookings: " + e.getMessage());
        }
        return bookings;
    }

    // Save flights to the file
    public static void saveFlights(List<Flight> flights) throws FlightBookingSystemException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FLIGHT_FILE))) {
            for (Flight flight : flights) {
                bw.write(flightToString(flight));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new FlightBookingSystemException("Error saving flights: " + e.getMessage(), e);
        }
    }

    // Save customers to the file
    public static void saveCustomers(List<Customer> customers) throws FlightBookingSystemException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CUSTOMER_FILE))) {
            for (Customer customer : customers) {
                bw.write(customerToString(customer));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new FlightBookingSystemException("Error saving customers: " + e.getMessage(), e);
        }
    }

    // Save bookings to the file
    public static void saveBookings(List<Booking> bookings) throws FlightBookingSystemException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKING_FILE))) {
            for (Booking booking : bookings) {
                bw.write(bookingToString(booking));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new FlightBookingSystemException("Error saving bookings: " + e.getMessage(), e);
        }
    }

    // Helper methods for parsing and converting data

    private static Flight parseFlight(String line, List<Customer> customers) throws FlightBookingSystemException {
        try {
            String[] parts = line.split(";");
            String[] flightDetails = parts[0].split(",");
            int id = Integer.parseInt(flightDetails[0]);
            String flightNumber = flightDetails[1];
            String origin = flightDetails[2];
            String destination = flightDetails[3];
            LocalDate departureDate = LocalDate.parse(flightDetails[4]);
            int capacity = Integer.parseInt(flightDetails[5]);
            double price = Double.parseDouble(flightDetails[6]);

            Flight flight = new Flight(id, flightNumber, origin, destination, departureDate, capacity, price);

            if (parts.length > 1) {
                String[] passengerIds = parts[1].split(",");
                for (String passengerId : passengerIds) {
                    try {
                        Customer customer = findCustomerById(customers, Integer.parseInt(passengerId));
                        if (customer != null) {
                            flight.addPassenger(customer);
                        }
                    } catch (NumberFormatException e) {
                        throw new FlightBookingSystemException("Invalid passenger ID: " + passengerId);
                    }
                }
            }
            return flight;
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new FlightBookingSystemException("Error parsing flight data: " + e.getMessage());
        }
    }

    private static Customer parseCustomer(String line) {
        String[] fields = line.split(",");
        if (fields.length < 4) {
            return null;
        }
        int id = Integer.parseInt(fields[0]);
        String name = fields[1];
        String phone = fields[2];
        String email = fields[3];
        Customer customer = new Customer(id, name, phone, email);
        
        // Handle deleted status if present (for backward compatibility)
        if (fields.length > 4) {
            boolean isDeleted = Boolean.parseBoolean(fields[4]);
            customer.setDeleted(isDeleted);
        }
        
        return customer;
    }

    private static Booking parseBooking(String line, List<Customer> customers, List<Flight> flights) throws FlightBookingSystemException {
        try {
            String[] parts = line.split(",");
            int bookingId = Integer.parseInt(parts[0]);
            int customerId = Integer.parseInt(parts[1]);
            int flightId = Integer.parseInt(parts[2]);

            Customer customer = findCustomerById(customers, customerId);
            Flight flight = findFlightById(flights, flightId);

            if (customer == null || flight == null) {
                throw new FlightBookingSystemException("Invalid customer or flight reference in booking data");
            }

            // Check if adding this booking would exceed capacity
            if (flight.isAtCapacity()) {
                System.out.println("Warning: Skipping booking " + bookingId + " as flight " + flight.getFlightNumber() + 
                    " is at capacity (" + flight.getCapacity() + ")");
                return null;
            }

            LocalDate bookingDate = LocalDate.now();
            Booking booking = new Booking(customer, flight, bookingDate);
            return booking;
        } catch (NumberFormatException e) {
            throw new FlightBookingSystemException("Error parsing booking data: " + e.getMessage());
        }
    }

    private static Customer findCustomerById(List<Customer> customers, int id) {
        for (Customer customer : customers) {
            if (customer.getId() == id) {
                return customer;
            }
        }
        return null;
    }

    private static Flight findFlightById(List<Flight> flights, int id) {
        for (Flight flight : flights) {
            if (flight.getId() == id) {
                return flight;
            }
        }
        return null;
    }

    private static String flightToString(Flight flight) {
        StringBuilder sb = new StringBuilder();
        sb.append(flight.getId()).append(",")
          .append(flight.getFlightNumber()).append(",")
          .append(flight.getOrigin()).append(",")
          .append(flight.getDestination()).append(",")
          .append(flight.getDepartureDate()).append(",")
          .append(flight.getCapacity()).append(",")
          .append(flight.getPrice()).append(",")
          .append(flight.isDeleted());

        if (!flight.getPassengers().isEmpty()) {
            sb.append(";");
            for (Customer passenger : flight.getPassengers()) {
                sb.append(passenger.getId()).append(",");
            }
        }
        return sb.toString();
    }

    private static String customerToString(Customer customer) {
        return String.format("%d,%s,%s,%s,%b",
            customer.getId(),
            customer.getName(),
            customer.getPhoneNumber(),
            customer.getEmail(),
            customer.isDeleted()
        );
    }

    private static String bookingToString(Booking booking) {
        return booking.getId() + "," + booking.getCustomer().getId() + "," + booking.getFlight().getId();
    }
}
