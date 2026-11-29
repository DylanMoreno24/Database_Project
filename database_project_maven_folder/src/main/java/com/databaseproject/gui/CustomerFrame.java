package com.databaseproject.gui;

import com.databaseproject.Customer;
import com.databaseproject.CustomerDAO;
import com.databaseproject.ReservationDAO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerFrame extends JFrame {
    private JTextField txtFirst, txtLast, txtPhone;
    private JList<String> customerList;
    private DefaultListModel<String> listModel;
    private CustomerDAO customerDAO;
    private ReservationDAO reservationDAO;

    // Define a "Modern" Color Palette
    private final Color PRIMARY_COLOR = new Color(45, 52, 71);   // Dark Navy
    private final Color ACCENT_COLOR = new Color(0, 123, 255);    // Bright Blue
    private final Color BACKGROUND_COLOR = new Color(248, 249, 250); // Off-white
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);

    public CustomerFrame() {
        customerDAO = new CustomerDAO();
        reservationDAO = new ReservationDAO();

        setTitle("Customer Management");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set Global Look and Feel
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BorderLayout(10, 10));

        // --- 1. TOP PANEL (Form) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new CompoundBorder(
                new MatteBorder(1, 1, 1, 1, Color.LIGHT_GRAY),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Labels and Fields
        txtFirst = new JTextField(20);
        txtLast = new JTextField(20);
        txtPhone = new JTextField(20);

        // Adding components to GridBagLayout for proper scaling
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1; formPanel.add(txtFirst, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1; formPanel.add(txtLast, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; formPanel.add(txtPhone, gbc);

        JButton btnAdd = new JButton("Add Customer");
        btnAdd.setBackground(ACCENT_COLOR);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(btnAdd, gbc);

        add(formPanel, BorderLayout.NORTH);

        // --- 2. CENTER PANEL (List) ---
        listModel = new DefaultListModel<>();
        customerList = new JList<>(listModel);
        customerList.setFont(MAIN_FONT);
        customerList.setSelectionBackground(ACCENT_COLOR);
        customerList.setSelectionForeground(Color.WHITE);
        customerList.setFixedCellHeight(30);

        JScrollPane scrollPane = new JScrollPane(customerList);
        scrollPane.setBorder(new LineBorder(Color.LIGHT_GRAY));
        add(scrollPane, BorderLayout.CENTER);

        // --- 3. BOTTOM PANEL (Actions) ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(BACKGROUND_COLOR);

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.addActionListener(e -> handleDelete());
        bottomPanel.add(btnDelete);

        add(bottomPanel, BorderLayout.SOUTH);

        // Logic
        btnAdd.addActionListener(e -> {
            if (txtFirst.getText().isEmpty() || txtLast.getText().isEmpty() || txtPhone.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }
            try {
                customerDAO.addCustomer(txtFirst.getText(), txtLast.getText(), txtPhone.getText());
                JOptionPane.showMessageDialog(this, "Customer added successfully!");
                refreshList();
                clearFields();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error adding customer.");
            }
        });

        refreshList();
    }

    private void handleDelete() {
        int selectedIdx = customerList.getSelectedIndex();
        if (selectedIdx == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer first.");
            return;
        }

        String selectedStr = customerList.getSelectedValue();
        int id = Integer.parseInt(selectedStr.split(" \\| ")[0]);

        try {
            List<com.databaseproject.Reservation> stays = reservationDAO.getStayDates(id);
            if (!stays.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cannot delete: Customer has active reservations.", "Blocked", JOptionPane.WARNING_MESSAGE);
            } else {
                int confirm = JOptionPane.showConfirmDialog(this, "Confirm deletion of Customer ID: " + id + "?");
                if (confirm == JOptionPane.YES_OPTION) {
                    customerDAO.deleteCustomer(id);
                    refreshList();
                    JOptionPane.showMessageDialog(this, "Customer deleted.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting customer.");
        }
    }

    private void refreshList() {
        listModel.clear();
        try {
            List<Customer> allCustomers = customerDAO.searchByName("");
            for (Customer c : allCustomers) {
                listModel.addElement(c.toString());
            }
        } catch (SQLException ex) {
            System.err.println("Error refreshing list: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtFirst.setText("");
        txtLast.setText("");
        txtPhone.setText("");
    }
}
