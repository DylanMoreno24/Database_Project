package com.databaseproject.gui;

import com.databaseproject.Employee;
import com.databaseproject.gui.ReservationMenu;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Hotel Management System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Display the name of the employee who logged in
        Employee emp = SessionManager.getEmployee();
        JLabel lblWelcome = new JLabel("Welcome, " + (emp != null ? emp.getFullName() : "User"));
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        add(lblWelcome, BorderLayout.NORTH);

        // Navigation Panel
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new FlowLayout());

        JButton btnCustomer = new JButton("Customer Menu");
        JButton btnReservation = new JButton("Reservation Menu");
        JButton btnDeleteReservation = new JButton("Delete Reservation");
        JButton btnSearch = new JButton("Search Menu");
        JButton btnRoomSearch = new JButton("Room Search");
        JButton btnExit = new JButton("Exit");

        navPanel.add(btnCustomer);
        navPanel.add(btnReservation);
        navPanel.add(btnDeleteReservation);
        navPanel.add(btnSearch);
        navPanel.add(btnRoomSearch);
        navPanel.add(btnExit);

        add(navPanel, BorderLayout.CENTER);

        // Actions
        btnCustomer.addActionListener(e -> new CustomerFrame().setVisible(true));
        btnReservation.addActionListener(e -> new ReservationMenu().setVisible(true));
        btnDeleteReservation.addActionListener(e -> new ReservationDelete().setVisible(true));
        btnSearch.addActionListener(e -> new SearchMenu().setVisible(true));
        btnRoomSearch.addActionListener(e -> new RoomSearch().setVisible(true));
        btnExit.addActionListener(e -> System.exit(0));
    }
}
