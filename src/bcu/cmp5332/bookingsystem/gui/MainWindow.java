package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.main.FlightBookingSystemException;
import bcu.cmp5332.bookingsystem.model.Flight;
import bcu.cmp5332.bookingsystem.model.Customer;
import bcu.cmp5332.bookingsystem.model.Booking;
import bcu.cmp5332.bookingsystem.model.FlightBookingSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class MainWindow extends JFrame implements ActionListener {

    private JMenuBar menuBar;
    private JMenu adminMenu;
    private JMenu flightsMenu;
    private JMenu bookingsMenu;
    private JMenu customersMenu;

    private JMenuItem adminExit;
    private JMenuItem flightsView;
    private JMenuItem flightsAdd;
    private JMenuItem flightsDel;
    private JMenuItem bookingsIssue;
    private JMenuItem bookingsUpdate;
    private JMenuItem bookingsCancel;
    private JMenuItem custView;
    private JMenuItem custAdd;
    private JMenuItem custDel;

    private FlightBookingSystem fbs;

    public MainWindow(FlightBookingSystem fbs) {
        this.fbs = fbs;
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setTitle("Flight Booking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);

        // Initialize menu bar
        menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        // Initialize Admin menu
        adminMenu = new JMenu("Admin");
        menuBar.add(adminMenu);
        adminExit = new JMenuItem("Exit");
        adminMenu.add(adminExit);
        adminExit.addActionListener(this);

        // Initialize Flights menu
        flightsMenu = new JMenu("Flights");
        menuBar.add(flightsMenu);
        flightsView = new JMenuItem("View");
        flightsAdd = new JMenuItem("Add");
        flightsDel = new JMenuItem("Delete");
        flightsMenu.add(flightsView);
        flightsMenu.add(flightsAdd);
        flightsMenu.add(flightsDel);
        
        for (int i = 0; i < flightsMenu.getItemCount(); i++) {
            flightsMenu.getItem(i).addActionListener(this);
        }

        // Initialize Bookings menu
        bookingsMenu = new JMenu("Bookings");
        menuBar.add(bookingsMenu);
        bookingsIssue = new JMenuItem("Issue");
        bookingsUpdate = new JMenuItem("Update");
        bookingsCancel = new JMenuItem("Cancel");
        bookingsMenu.add(bookingsIssue);
        bookingsMenu.add(bookingsUpdate);
        bookingsMenu.add(bookingsCancel);
        
        for (int i = 0; i < bookingsMenu.getItemCount(); i++) {
            bookingsMenu.getItem(i).addActionListener(this);
        }

        // Initialize Customers menu
        customersMenu = new JMenu("Customers");
        menuBar.add(customersMenu);
        custView = new JMenuItem("View");
        custAdd = new JMenuItem("Add");
        custDel = new JMenuItem("Delete");
        customersMenu.add(custView);
        customersMenu.add(custAdd);
        customersMenu.add(custDel);
        
        custView.addActionListener(this);
        custAdd.addActionListener(this);
        custDel.addActionListener(this);

        // Initialize toolbar
        JToolBar toolBar = new JToolBar();
        toolBar.add(createShowFlightsButton());
        toolBar.add(createShowCustomersButton());
        toolBar.add(createAddFlightButton());
        toolBar.add(createAddCustomerButton());
        toolBar.add(createDeleteFlightButton());
        toolBar.add(createDeleteCustomerButton());
        
        add(toolBar, BorderLayout.NORTH);
        
        setLocationRelativeTo(null);
        setVisible(true);
        displayFlights();
    }

    public FlightBookingSystem getFlightBookingSystem() {
        return fbs;
    }

    private void initialize() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        setTitle("Flight Booking Management System");

        menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        adminMenu = new JMenu("Admin");
        menuBar.add(adminMenu);

        adminExit = new JMenuItem("Exit");
        adminMenu.add(adminExit);
        adminExit.addActionListener(this);

        flightsMenu = new JMenu("Flights");
        menuBar.add(flightsMenu);

        flightsView = new JMenuItem("View");
        flightsAdd = new JMenuItem("Add");
        flightsDel = new JMenuItem("Delete");
        flightsMenu.add(flightsView);
        flightsMenu.add(flightsAdd);
        flightsMenu.add(flightsDel);

        for (int i = 0; i < flightsMenu.getItemCount(); i++) {
            flightsMenu.getItem(i).addActionListener(this);
        }

        bookingsMenu = new JMenu("Bookings");
        bookingsIssue = new JMenuItem("Issue");
        bookingsUpdate = new JMenuItem("Update");
        bookingsCancel = new JMenuItem("Cancel");
        bookingsMenu.add(bookingsIssue);
        bookingsMenu.add(bookingsUpdate);
        bookingsMenu.add(bookingsCancel);

        for (int i = 0; i < bookingsMenu.getItemCount(); i++) {
            bookingsMenu.getItem(i).addActionListener(this);
        }

        customersMenu = new JMenu("Customers");
        menuBar.add(customersMenu);

        custView = new JMenuItem("View");
        custAdd = new JMenuItem("Add");
        custDel = new JMenuItem("Delete");

        customersMenu.add(custView);
        customersMenu.add(custAdd);
        customersMenu.add(custDel);

        custView.addActionListener(this);
        custAdd.addActionListener(this);
        custDel.addActionListener(this);

        initializeDeleteMenuItems();

        setSize(800, 500);
        setVisible(true);
        setAutoRequestFocus(true);
        toFront();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void initializeDeleteMenuItems() {
        JMenu manageMenu = new JMenu("Manage");
        menuBar.add(manageMenu);

        JMenuItem deleteFlightItem = new JMenuItem("Delete Flight");
        deleteFlightItem.addActionListener(e -> handleDeleteFlight());
        manageMenu.add(deleteFlightItem);

        JMenuItem deleteCustomerItem = new JMenuItem("Delete Customer");
        deleteCustomerItem.addActionListener(e -> handleDeleteCustomer());
        manageMenu.add(deleteCustomerItem);
    }

    private void executeWithTransaction(Runnable action) {
        try {
            fbs.beginTransaction();
            action.run();
            fbs.commit();
        } catch (FlightBookingSystemException e) {
            JOptionPane.showMessageDialog(this, 
                "Operation failed and changes were rolled back. Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == adminExit) {
            try {
                fbs.commit();
            } catch (FlightBookingSystemException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(0);
        } else if (ae.getSource() == flightsView) {
            displayFlights();
        } else if (ae.getSource() == flightsAdd) {
            executeWithTransaction(() -> new AddFlightWindow(this));
        } else if (ae.getSource() == flightsDel) {
            handleDeleteFlight();
        } else if (ae.getSource() == bookingsIssue) {
            executeWithTransaction(() -> new IssueBookingWindow(this));
        } else if (ae.getSource() == bookingsUpdate) {
            handleUpdateBooking();
        } else if (ae.getSource() == bookingsCancel) {
            String customerIdStr = JOptionPane.showInputDialog(this, "Enter Customer ID:");
            if (customerIdStr != null && !customerIdStr.trim().isEmpty()) {
                try {
                    int customerId = Integer.parseInt(customerIdStr);
                    Customer customer = fbs.getCustomerByID(customerId);
                    if (customer != null) {
                        new BookingDetailsWindow(this, customer, false); // false indicates cancel mode
                    } else {
                        JOptionPane.showMessageDialog(this, "Customer not found", 
                            "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid Customer ID format", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (ae.getSource() == custView) {
            displayAllCustomers();
        } else if (ae.getSource() == custAdd) {
            executeWithTransaction(() -> new AddCustomerWindow(this));
        } else if (ae.getSource() == custDel) {
            handleDeleteCustomer();
        }
    }

    public void displayFlights() {
        List<Flight> flightsList = fbs.getFlights();
        String[] columns = new String[]{"Flight No", "Origin", "Destination", "Departure Date", "Capacity", "Price", "Passengers"};
        Object[][] data = new Object[flightsList.size()][7];

        for (int i = 0; i < flightsList.size(); i++) {
            Flight flight = flightsList.get(i);
            data[i][0] = flight.getFlightNumber();
            data[i][1] = flight.getOrigin();
            data[i][2] = flight.getDestination();
            data[i][3] = flight.getDepartureDate();
            data[i][4] = flight.getCapacity();
            data[i][5] = String.format("£%.2f", flight.getPrice());
            data[i][6] = "View Passengers";
        }

        JTable table = new JTable(data, columns);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    Flight selectedFlight = flightsList.get(row);
                    new PassengerListWindow(this, selectedFlight);
                }
            }
        });
        
        this.getContentPane().removeAll();
        this.getContentPane().add(new JScrollPane(table));
        this.revalidate();
    }

    public void displayAllCustomers() {
        List<Customer> customersList = fbs.getCustomers();
        new CustomerListWindow(this, customersList);
    }

    private void handleDeleteFlight() {
        String flightIdStr = JOptionPane.showInputDialog(this, "Enter Flight ID to delete:");
        if (flightIdStr != null && !flightIdStr.trim().isEmpty()) {
            try {
                int flightId = Integer.parseInt(flightIdStr);
                executeWithTransaction(() -> {
                    try {
                        Flight flight = fbs.getFlightByID(flightId);
                        if (flight == null) {
                            JOptionPane.showMessageDialog(this, 
                                "Flight not found.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        
                        int confirm = JOptionPane.showConfirmDialog(this,
                            "Are you sure you want to delete this flight?",
                            "Confirm Delete",
                            JOptionPane.YES_NO_OPTION);
                            
                        if (confirm == JOptionPane.YES_OPTION) {
                            fbs.deleteFlight(flightId);
                            JOptionPane.showMessageDialog(this, 
                                "Flight deleted successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                            displayFlights(); // Refresh the flight list
                        }
                    } catch (FlightBookingSystemException ex) {
                        JOptionPane.showMessageDialog(this, 
                            ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                });
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid Flight ID format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleDeleteCustomer() {
        String customerIdStr = JOptionPane.showInputDialog(this, "Enter Customer ID to delete:");
        if (customerIdStr != null && !customerIdStr.trim().isEmpty()) {
            try {
                int customerId = Integer.parseInt(customerIdStr);
                executeWithTransaction(() -> {
                    try {
                        Customer customer = fbs.getCustomerByID(customerId);
                        if (customer == null) {
                            JOptionPane.showMessageDialog(this, 
                                "Customer not found.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        
                        int confirm = JOptionPane.showConfirmDialog(this,
                            "Are you sure you want to delete this customer?\nAll their bookings will be cancelled.",
                            "Confirm Delete",
                            JOptionPane.YES_NO_OPTION);
                            
                        if (confirm == JOptionPane.YES_OPTION) {
                            fbs.deleteCustomer(customerId);
                            JOptionPane.showMessageDialog(this, 
                                "Customer deleted successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                            displayAllCustomers();
                        }
                    } catch (FlightBookingSystemException ex) {
                        JOptionPane.showMessageDialog(this, 
                            ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                });
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid Customer ID format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton createDeleteFlightButton() {
        JButton deleteFlightButton = new JButton("Delete Flight");
        deleteFlightButton.addActionListener(e -> handleDeleteFlight());
        return deleteFlightButton;
    }

    private JButton createDeleteCustomerButton() {
        JButton deleteCustomerButton = new JButton("Delete Customer");
        deleteCustomerButton.addActionListener(e -> handleDeleteCustomer());
        return deleteCustomerButton;
    }

    private JButton createShowFlightsButton() {
        JButton showFlightsButton = new JButton("Show Flights");
        showFlightsButton.addActionListener(e -> displayFlights());
        return showFlightsButton;
    }

    private JButton createShowCustomersButton() {
        JButton showCustomersButton = new JButton("Show Customers");
        showCustomersButton.addActionListener(e -> displayAllCustomers());
        return showCustomersButton;
    }

    private JButton createAddFlightButton() {
        JButton addFlightButton = new JButton("Add Flight");
        addFlightButton.addActionListener(e -> executeWithTransaction(() -> new AddFlightWindow(this)));
        return addFlightButton;
    }

    private JButton createAddCustomerButton() {
        JButton addCustomerButton = new JButton("Add Customer");
        addCustomerButton.addActionListener(e -> executeWithTransaction(() -> new AddCustomerWindow(this)));
        return addCustomerButton;
    }

    public void displayBookings(List<Booking> bookings) {
        String[] columns = new String[]{
            "Booking ID", 
            "Flight No", 
            "Customer", 
            "Booking Date", 
            "Status", 
            "Flight Price", 
            "Additional Fees", 
            "Total Price"
        };
        
        Object[][] data = new Object[bookings.size()][8];

        for (int i = 0; i < bookings.size(); i++) {
            Booking booking = bookings.get(i);
            data[i][0] = booking.getId();
            data[i][1] = booking.getFlight().getFlightNumber();
            data[i][2] = booking.getCustomer().getName();
            data[i][3] = booking.getBookingDate();
            data[i][4] = booking.getStatus();
            data[i][5] = String.format("£%.2f", booking.getFlight().getPrice());
            data[i][6] = String.format("£%.2f", booking.getAdditionalFees());
            data[i][7] = String.format("£%.2f", booking.getTotalPrice());
        }

        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(70);  // Booking ID
        table.getColumnModel().getColumn(1).setPreferredWidth(70);  // Flight No
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // Customer
        table.getColumnModel().getColumn(3).setPreferredWidth(100); // Booking Date
        table.getColumnModel().getColumn(4).setPreferredWidth(70);  // Status
        table.getColumnModel().getColumn(5).setPreferredWidth(80);  // Flight Price
        table.getColumnModel().getColumn(6).setPreferredWidth(100); // Additional Fees
        table.getColumnModel().getColumn(7).setPreferredWidth(80);  // Total Price
        
        // Center align all columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Add selection listener for viewing booking details
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    Booking selectedBooking = bookings.get(row);
                    new BookingDetailsWindow(this, selectedBooking.getCustomer(), false); // false for view mode
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        this.getContentPane().removeAll();
        this.getContentPane().add(scrollPane);
        this.revalidate();
    }

    private void handleUpdateBooking() {
        String customerIdStr = JOptionPane.showInputDialog(this, "Enter Customer ID:");
        if (customerIdStr != null && !customerIdStr.trim().isEmpty()) {
            try {
                int customerId = Integer.parseInt(customerIdStr);
                Customer customer = fbs.getCustomerByID(customerId);
                if (customer != null) {
                    new BookingDetailsWindow(this, customer, true); // true indicates update mode
                } else {
                    JOptionPane.showMessageDialog(this, "Customer not found", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Customer ID format", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
