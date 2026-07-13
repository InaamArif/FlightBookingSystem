package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import javax.swing.*;
import java.awt.*;

public class AddCustomerWindow extends JFrame {
    
    private MainWindow mw;
    private JTextField nameField = new JTextField(20);
    private JTextField phoneField = new JTextField(20);
    private JTextField emailField = new JTextField(20);
    
    public AddCustomerWindow(MainWindow mw) {
        this.mw = mw;
        setTitle("Add New Customer");
        setSize(300, 200);
        setLocationRelativeTo(mw);
        setLayout(new GridLayout(4, 2, 10, 10));
        
        add(new JLabel("Name:"));
        add(nameField);
        add(new JLabel("Phone:"));
        add(phoneField);
        add(new JLabel("Email:"));
        add(emailField);
        
        JButton addButton = new JButton("Add Customer");
        JButton cancelButton = new JButton("Cancel");
        
        addButton.addActionListener(e -> addCustomer());
        cancelButton.addActionListener(e -> dispose());
        
        add(addButton);
        add(cancelButton);
        
        setVisible(true);
    }
    
    private void addCustomer() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Customer customer = new Customer(mw.getFlightBookingSystem().getNextCustomerId(), 
                name, phone, email);
            mw.getFlightBookingSystem().addCustomer(customer);
            dispose();
            mw.displayAllCustomers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
