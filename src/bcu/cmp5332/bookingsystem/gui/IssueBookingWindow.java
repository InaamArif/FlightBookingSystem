package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Flight;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class IssueBookingWindow extends JFrame {
    
    private MainWindow mw;
    private JTextField customerIdField = new JTextField(20);
    private JTextField flightIdField = new JTextField(20);
    
    public IssueBookingWindow(MainWindow mw) {
        this.mw = mw;
        setTitle("Issue New Booking");
        setSize(300, 150);
        setLocationRelativeTo(mw);
        setLayout(new GridLayout(3, 2, 10, 10));
        
        add(new JLabel("Customer ID:"));
        add(customerIdField);
        add(new JLabel("Flight ID:"));
        add(flightIdField);
        
        JButton issueButton = new JButton("Issue Booking");
        JButton cancelButton = new JButton("Cancel");
        
        issueButton.addActionListener(e -> issueBooking());
        cancelButton.addActionListener(e -> dispose());
        
        add(issueButton);
        add(cancelButton);
        
        setVisible(true);
    }
    
    private void issueBooking() {
        try {
            int customerId = Integer.parseInt(customerIdField.getText().trim());
            int flightId = Integer.parseInt(flightIdField.getText().trim());
            
            Customer customer = mw.getFlightBookingSystem().getCustomerByID(customerId);
            Flight flight = mw.getFlightBookingSystem().getFlightByID(flightId);
            LocalDate bookingDate = mw.getFlightBookingSystem().getSystemDate();
            
            mw.getFlightBookingSystem().addBooking(customer, flight, bookingDate);
            
            JOptionPane.showMessageDialog(this, "Booking added successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            mw.displayFlights();
            
        } catch (FlightBookingSystemException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid customer and flight IDs", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
} 