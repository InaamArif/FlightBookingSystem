package bcu.cmp5332.bookingsystem.gui;

import bcu.cmp5332.bookingsystem.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerListWindow extends JFrame {
    
    private MainWindow mainWindow;
    
    public CustomerListWindow(MainWindow parent, List<Customer> customers) {
        this.mainWindow = parent;
        setTitle("Customer List");
        setSize(600, 400);
        setLocationRelativeTo(parent);

        String[] columns = {"ID", "Name", "Phone", "Email", "Bookings Count"};
        Object[][] data = new Object[customers.size()][5];

        for (int i = 0; i < customers.size(); i++) {
            Customer customer = customers.get(i);
            data[i][0] = customer.getId();
            data[i][1] = customer.getName();
            data[i][2] = customer.getPhoneNumber();
            data[i][3] = customer.getEmail();
            data[i][4] = customer.getBookings().size();
        }

        JTable table = new JTable(data, columns);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    Customer selectedCustomer = customers.get(row);
                    new BookingDetailsWindow(mainWindow, selectedCustomer, false);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        setVisible(true);
    }
}
