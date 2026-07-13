package bcu.cmp5332.bookingsystem.Test;

import bcu.cmp5332.bookingsystem.model.*;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.io.File;

public class DataStorageTest {
    
    private static final String TEST_FLIGHTS_FILE = "test_flights.txt";
    private static final String TEST_CUSTOMERS_FILE = "test_customers.txt";
    
    @Before
    public void setUp() {
        // Delete files that were used for the test
        deleteTestFiles();
    }
    
    @After
    public void tearDown() {
        // Delete files that were used for the test
        deleteTestFiles();
    }
    
    @Test
    public void testSaveAndLoadFlight() throws Exception {
        Flight originalFlight = new Flight(1, "FL100", "London", "Paris", 
            LocalDate.now(), 150, 199.99);
        
        List<Flight> flights = List.of(originalFlight);
        DataStorage.saveFlights(flights); //save flights data to file
        
        List<Flight> loadedFlights = DataStorage.loadFlights(new ArrayList<>());
        assertFalse(loadedFlights.isEmpty());
        
        Flight loadedFlight = loadedFlights.get(0);
        assertEquals(originalFlight.getId(), loadedFlight.getId());
        assertEquals(originalFlight.getCapacity(), loadedFlight.getCapacity());
        assertEquals(originalFlight.getPrice(), loadedFlight.getPrice(), 0.01);
    }
    
    @Test
    public void testSaveAndLoadCustomer() throws Exception {
        Customer originalCustomer = new Customer(1, "John Doe", "1234567890", 
            "john@example.com");
        
        List<Customer> customers = List.of(originalCustomer);
        DataStorage.saveCustomers(customers); //Save customer data to file
        
        List<Customer> loadedCustomers = DataStorage.loadCustomers();
        assertFalse(loadedCustomers.isEmpty());
        
        Customer loadedCustomer = loadedCustomers.get(0);
        assertEquals(originalCustomer.getName(), loadedCustomer.getName());
        assertEquals(originalCustomer.getPhoneNumber(), loadedCustomer.getPhoneNumber());
        assertEquals(originalCustomer.getEmail(), loadedCustomer.getEmail());
    }
    
    private void deleteTestFiles() {
        new File(TEST_FLIGHTS_FILE).delete();
        new File(TEST_CUSTOMERS_FILE).delete();
    }
}