package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.commands.AddFlight;
import bcu.cmp5332.bookingsystem.commands.Command;
import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AddFlightWindow extends JFrame implements ActionListener {

    private final MainWindow mw;

    private JTextField flightNumberField;
    private JTextField originField;
    private JTextField destinationField;
    private JTextField departureDateField;
    private JTextField capacityField;
    private JTextField priceField;
    private JButton addButton;
    private JButton cancelButton;

    public AddFlightWindow(MainWindow mw) {
        this.mw = mw;
        initialize();
    }

    private void initialize() {
        setTitle("Add Flight");
        setSize(400, 300);
        setLayout(new GridLayout(7, 2, 10, 10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Create and add input fields
        add(new JLabel("Flight Number:"));
        flightNumberField = new JTextField();
        add(flightNumberField);

        add(new JLabel("Origin:"));
        originField = new JTextField();
        add(originField);

        add(new JLabel("Destination:"));
        destinationField = new JTextField();
        add(destinationField);

        add(new JLabel("Departure Date (YYYY-MM-DD):"));
        departureDateField = new JTextField();
        add(departureDateField);

        add(new JLabel("Capacity:"));
        capacityField = new JTextField();
        add(capacityField);

        add(new JLabel("Price:"));
        priceField = new JTextField();
        add(priceField);

        // Add buttons
        addButton = new JButton("Add");
        addButton.addActionListener(this);
        add(addButton);

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        add(cancelButton);

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            try {
                // Validate and collect inputs
                String flightNumber = flightNumberField.getText().trim();
                String origin = originField.getText().trim();
                String destination = destinationField.getText().trim();
                LocalDate departureDate = parseDate(departureDateField.getText().trim());
                int capacity = parseInteger(capacityField.getText().trim(), "Capacity");
                double price = parseDouble(priceField.getText().trim(), "Price");

                // Generate unique ID for the flight
                int flightId = mw.getFlightBookingSystem().getNextFlightId();

                // Execute the AddFlight command
                Command addFlight = new AddFlight(flightId, flightNumber, origin, destination, departureDate, capacity, price);
                addFlight.execute(mw.getFlightBookingSystem());

                // Confirmation message and refresh flights list
                JOptionPane.showMessageDialog(this, "Flight added successfully!");
                mw.displayFlights();
                dispose();

            } catch (FlightBookingSystemException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Error: Capacity and Price must be valid numbers.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private LocalDate parseDate(String dateStr) throws FlightBookingSystemException {
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException ex) {
            throw new FlightBookingSystemException("Invalid date format. Please use YYYY-MM-DD.");
        }
    }

    private int parseInteger(String intStr, String fieldName) throws NumberFormatException {
        return Integer.parseInt(intStr);
    }

    private double parseDouble(String doubleStr, String fieldName) throws NumberFormatException {
        return Double.parseDouble(doubleStr);
    }
}
