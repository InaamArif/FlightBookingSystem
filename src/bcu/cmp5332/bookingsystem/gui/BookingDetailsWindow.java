package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.Flight;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BookingDetailsWindow extends JFrame {
    
    private static final long serialVersionUID = 1L;
    private MainWindow mw;
    private Customer customer;
    private JTable table;
    private DefaultTableModel model;
    private boolean updateMode;

    public BookingDetailsWindow(MainWindow mw, Customer customer, boolean updateMode) {
        this.mw = mw;
        this.customer = customer;
        this.updateMode = updateMode;
        setTitle(updateMode ? "Update Booking" : "Booking Details");
        setSize(800, 300);
        setLocationRelativeTo(mw);

        // Customer info panel
        JPanel customerPanel = new JPanel(new GridLayout(3, 1));
        customerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        customerPanel.add(new JLabel("Customer: " + customer.getName()));
        customerPanel.add(new JLabel("Phone: " + customer.getPhoneNumber()));
        customerPanel.add(new JLabel("Email: " + customer.getEmail()));
        add(customerPanel, BorderLayout.NORTH);

        // Initialize table model first
        String[] columns = {
            "Booking ID",
            "Flight No.", 
            "Origin", 
            "Destination", 
            "Date", 
            "Flight Price",
            "Additional Fees",
            "Total Price",
            "Status"
        };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setEnabled(true);
        
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        if (updateMode) {
            JButton updateButton = new JButton("Update Booking");
            updateButton.addActionListener(e -> handleUpdateBooking());
            buttonPanel.add(updateButton);
        } else {
            JButton cancelButton = new JButton("Cancel Booking");
            cancelButton.addActionListener(e -> handleCancelBooking());
            buttonPanel.add(cancelButton);
        }
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshBookingsTable();
        setVisible(true);
    }

    private void refreshBookingsTable() {
        model.setRowCount(0);
        for (Booking booking : customer.getBookings()) {
            model.addRow(new Object[]{
                booking.getId(),
                booking.getFlight().getFlightNumber(),
                booking.getFlight().getOrigin(),
                booking.getFlight().getDestination(),
                booking.getFlight().getDepartureDate(),
                String.format("£%.2f", booking.getFlight().getPrice()),
                String.format("£%.2f", booking.getAdditionalFees()),
                String.format("£%.2f", booking.getTotalPrice()),
                booking.getStatus()
            });
        }
    }

    private void handleUpdateBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to update", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to update this booking?\nA rebooking fee of £75 will be applied.",
            "Confirm Update",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            for (Booking booking : customer.getBookings()) {
                if (booking.getId() == bookingId) {
                    try {
                        String newFlightIdStr = JOptionPane.showInputDialog(this, "Enter new Flight ID:");
                        if (newFlightIdStr != null && !newFlightIdStr.trim().isEmpty()) {
                            int newFlightId = Integer.parseInt(newFlightIdStr);
                            Flight newFlight = mw.getFlightBookingSystem().getFlightByID(newFlightId);
                            
                            if (newFlight == null) {
                                throw new FlightBookingSystemException("Flight not found");
                            }
                            
                            if (newFlight.getPassengers().size() >= newFlight.getCapacity()) {
                                throw new FlightBookingSystemException("Flight " + newFlight.getFlightNumber() + 
                                    " is at full capacity (" + newFlight.getCapacity() + " passengers)");
                            }
                            
                            booking.rebook(newFlight);
                            refreshBookingsTable();
                            JOptionPane.showMessageDialog(this, "Booking updated successfully!");
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Invalid Flight ID format", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    } catch (FlightBookingSystemException ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                    break;
                }
            }
        }
    }

    private void handleCancelBooking() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to cancel", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int bookingId = (int) model.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to cancel this booking?\nA cancellation fee of £50 will be applied.",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            for (Booking booking : customer.getBookings()) {
                if (booking.getId() == bookingId) {
                    booking.cancel();
                    refreshBookingsTable();
                    JOptionPane.showMessageDialog(this, "Booking cancelled successfully!");
                    break;
                }
            }
        }
    }
} 