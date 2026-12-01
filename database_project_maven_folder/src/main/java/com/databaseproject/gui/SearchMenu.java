package com.databaseproject.gui;

import com.databaseproject.Customer;
import com.databaseproject.CustomerDAO;
import com.databaseproject.Employee;
import com.databaseproject.Reservation;
import com.databaseproject.ReservationDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Employee-facing Swing screen for searching customers by name or ID and viewing their reservation duration or total cost
 * Name searches may return multiple customers. For each match, reservation dates, duration, and individual charges are shown
 */
public class SearchMenu extends JFrame {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final JTextField searchField = new JTextField(22);
    private final JTextArea resultsArea = new JTextArea();
    private final JRadioButton nameSearch = new JRadioButton("Customer name", true);
    private final JRadioButton idSearch = new JRadioButton("Customer ID");
    private final JComboBox<String> displayPicker =
            new JComboBox<>(new String[]{"Total duration (nights)", "Total cost"});

    /**
     * Builds the customer search form and results area.
     */
    public SearchMenu() {
        setTitle("Customer Search");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        Employee employee = SessionManager.getEmployee();
        JLabel employeeLabel = new JLabel(employee == null
                ? "Employee session required"
                : "Signed in as " + employee.getFullName());
        employeeLabel.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        ButtonGroup searchType = new ButtonGroup();
        searchType.add(nameSearch);
        searchType.add(idSearch);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        controls.add(nameSearch, gbc);
        gbc.gridx = 1;
        controls.add(idSearch, gbc);
        gbc.gridx = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        controls.add(searchField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        controls.add(new JLabel("Display:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        controls.add(displayPicker, gbc);
        gbc.gridx = 3;
        gbc.gridwidth = 1;
        JButton searchButton = new JButton("Search");
        controls.add(searchButton, gbc);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(employeeLabel, BorderLayout.NORTH);
        topPanel.add(controls, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        resultsArea.setEditable(false);
        resultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultsArea.setMargin(new Insets(8, 8, 8, 8));
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        searchButton.addActionListener(event -> searchCustomers());
        searchField.addActionListener(event -> searchCustomers());
    }

    /**
     * Searches for matching customers and displays the selected summary
     */
    private void searchCustomers() {
        if (SessionManager.getEmployee() == null) {
            showError("Sign in as an employee before searching customer records.");
            return;
        }

        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            showError("Enter a customer name or ID.");
            return;
        }

        try {
            List<Customer> customers;
            if (idSearch.isSelected()) {
                int customerID;
                try {
                    customerID = Integer.parseInt(query);
                } catch (NumberFormatException ex) {
                    showError("Customer ID must be a whole number.");
                    return;
                }

                Customer customer = customerDAO.findById(customerID);
                customers = customer == null ? List.of() : List.of(customer);
            } else {
                customers = customerDAO.searchByName(query);
            }

            if (customers.isEmpty()) {
                resultsArea.setText("No matching customers found.");
                return;
            }

            StringBuilder output = new StringBuilder();
            for (Customer customer : customers) {
                List<Reservation> reservations =
                        reservationDAO.getStayDates(customer.getCustomerID());
                String customerName = customer.getFirstName() + " " + customer.getLastName();

                output.append("Customer: ").append(customerName)
                        .append(" (ID ").append(customer.getCustomerID()).append(")\n");

                if (displayPicker.getSelectedIndex() == 0) {
                    long totalNights = reservations.stream()
                            .mapToLong(reservation -> ChronoUnit.DAYS.between(
                                    reservation.getCheckInDate().toLocalDate(),
                                    reservation.getCheckOutDate().toLocalDate()))
                            .sum();
                    output.append("Total duration: ").append(totalNights).append(" night(s)\n");
                } else {
                    output.append("Total cost: $")
                            .append(String.format("%.2f",
                                    reservationDAO.getTotalCost(customer.getCustomerID())))
                            .append("\n");
                }

                if (reservations.isEmpty()) {
                    output.append("No reservations.\n");
                } else {
                    for (Reservation reservation : reservations) {
                        long nights = ChronoUnit.DAYS.between(
                                reservation.getCheckInDate().toLocalDate(),
                                reservation.getCheckOutDate().toLocalDate());
                        output.append("  Reservation ").append(reservation.getPkReservationID())
                                .append(": ").append(reservation.getCheckInDate())
                                .append(" to ").append(reservation.getCheckOutDate())
                                .append(" (").append(nights).append(" night(s))")
                                .append(" | $").append(String.format("%.2f", reservation.getPrice()))
                                .append("\n");
                    }
                }
                output.append("\n");
            }
            resultsArea.setText(output.toString());
            resultsArea.setCaretPosition(0);
        } catch (SQLException ex) {
            showError("Unable to search customer reservations: " + ex.getMessage());
        }
    }

    /**
     * Displays a customer-search error to the user.
     *
     * @param message error detail to display
     */
    private void showError(String message) {
            JOptionPane.showMessageDialog(this, message, "Search Error", JOptionPane.ERROR_MESSAGE);
    }
}
