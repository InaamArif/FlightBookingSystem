package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.Customer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PassengerListWindow extends JFrame {
    
    public PassengerListWindow(JFrame parent, Flight flight) {
        setTitle("Passengers for Flight " + flight.getFlightNumber());
        setSize(400, 300);
        setLocationRelativeTo(parent);
        
        // Flight info panel
        JPanel flightPanel = new JPanel(new GridLayout(2, 1));
        flightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        flightPanel.add(new JLabel("Flight: " + flight.getFlightNumber()));
        flightPanel.add(new JLabel("Route: " + flight.getOrigin() + " to " + flight.getDestination()));
        add(flightPanel, BorderLayout.NORTH);
        
        // Passengers table
        List<Customer> passengers = flight.getPassengers();
        String[] columns = {"ID", "Name", "Phone", "Email"};
        Object[][] data = new Object[passengers.size()][4];
        
        for (int i = 0; i < passengers.size(); i++) {
            Customer passenger = passengers.get(i);
            data[i][0] = passenger.getId();
            data[i][1] = passenger.getName();
            data[i][2] = passenger.getPhoneNumber();
            data[i][3] = passenger.getEmail();
        }
        
        JTable table = new JTable(data, columns);
        table.setEnabled(false);
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Close button
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        setVisible(true);
    }
} 