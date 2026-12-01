package com.databaseproject.gui;

import com.databaseproject.ReservationDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Allows a signed-in employee to delete a reservation by ID.
 */
public class ReservationDelete extends JFrame {
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final JTextField reservationIdField = new JTextField();

    public ReservationDelete() {
        setTitle("Delete Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 160);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.add(new JLabel("Reservation ID:"));
        form.add(reservationIdField);
        form.add(new JLabel());

        JButton deleteButton = new JButton("Delete Reservation");
        form.add(deleteButton);
        add(form, BorderLayout.CENTER);

        deleteButton.addActionListener(event -> deleteReservation());
    }

    private void deleteReservation() {
        if (SessionManager.getEmployee() == null) {
            showError("An employee must be signed in to delete a reservation.");
            return;
        }

        int reservationId;
        try {
            reservationId = Integer.parseInt(reservationIdField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Enter a valid reservation ID.");
            return;
        }

        if (reservationId <= 0) {
            showError("Reservation ID must be a positive number.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete reservation " + reservationId + "?",
                "Confirm Reservation Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (reservationDAO.deleteReservation(reservationId)) {
                JOptionPane.showMessageDialog(this, "Reservation deleted successfully.");
                reservationIdField.setText("");
            } else {
                showError("No reservation was found with ID " + reservationId + ".");
            }
        } catch (SQLException ex) {
            showError("Unable to delete reservation: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Reservation Error", JOptionPane.ERROR_MESSAGE);
    }
}
