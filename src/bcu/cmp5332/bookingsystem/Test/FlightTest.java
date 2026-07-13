package bcu.cmp5332.bookingsystem.Test;

import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.Customer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

public class FlightTest {
    
    @Test
    public void testFlightConstructorWithCapacityAndPrice() {
        LocalDate departureDate = LocalDate.now().plusDays(7);
        Flight flight = new Flight(1, "FL100", "London", "Paris", departureDate, 150, 199.99);
        
        assertEquals(1, flight.getId());
        assertEquals("FL100", flight.getFlightNumber());
        assertEquals("London", flight.getOrigin());
        assertEquals("Paris", flight.getDestination());
        assertEquals(departureDate, flight.getDepartureDate());
        assertEquals(150, flight.getCapacity());
        assertEquals(199.99, flight.getPrice(), 0.01);
        assertTrue(flight.getPassengers().isEmpty());
    }

    @Test
    public void testAddPassengerWithinCapacity() throws FlightBookingSystemException {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Flight flight = new Flight(1, "FL100", "London", "Paris", tomorrow, 2, 199.99);
        Customer customer1 = new Customer(1, "John Doe", "1234567890", "john@example.com");
        Customer customer2 = new Customer(2, "Jane Doe", "0987654321", "jane@example.com");
        
        flight.addPassenger(customer1);
        assertEquals(1, flight.getPassengers().size());
        
        flight.addPassenger(customer2);
        assertEquals(2, flight.getPassengers().size());
    }

    @Test(expected = FlightBookingSystemException.class)
    public void testAddPassengerBeyondCapacity() throws FlightBookingSystemException {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Flight flight = new Flight(1, "FL100", "London", "Paris", tomorrow, 1, 199.99);
        Customer customer1 = new Customer(1, "John Doe", "1234567890", "john@example.com");
        Customer customer2 = new Customer(2, "Jane Doe", "0987654321", "jane@example.com");
        
        flight.addPassenger(customer1);
        flight.addPassenger(customer2); // This should throw FlightBookingSystemException
    }
}