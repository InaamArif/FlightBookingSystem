package bcu.cmp5332.bookingsystem.Test;

import bcu.cmp5332.bookingsystem.model.Customer;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

public class CustomerTest {
    
    @Before
    public void setUp() {
        // Reset any static state if needed
    }
    
    @Test
    public void testCustomerConstructorWithEmail() {
        Customer customer = new Customer(1, "John Doe", "1234567890", "john@example.com");
        
        // Don't test the ID since it's auto-generated
        assertEquals("John Doe", customer.getName());
        assertEquals("1234567890", customer.getPhoneNumber());
        assertEquals("john@example.com", customer.getEmail());
        assertTrue(customer.getBookings().isEmpty());
    }

    @Test
    public void testCustomerSetEmail() {
        Customer customer = new Customer(1, "John Doe", "1234567890", "john@example.com");
        customer.setEmail("newemail@example.com");
        assertEquals("newemail@example.com", customer.getEmail());
    }
    
    @Test
    public void testCustomerDetails() {
        Customer customer = new Customer(1, "John Doe", "1234567890", "john@example.com");
        String details = customer.getDetailsShort();
        assertTrue(details.contains("John Doe"));
        assertTrue(details.contains("1234567890"));
        assertTrue(details.contains("john@example.com"));
    }
}
