package com.databaseproject.gui;

import com.databaseproject.Room;
import com.databaseproject.RoomDAO;
import com.databaseproject.Employee;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Employee-facing Swing window for finding rooms available during a date range
 *
 * Dates are entered in YYYY-MM-DD. Matching rooms are retrieved through RoomDAO and shown with their nightly rates
 */
public class RoomSearch extends JFrame {
    private final RoomDAO roomDAO = new RoomDAO();
    private final JTextField checkInField = new JTextField(12);
    private final JTextField checkOutField = new JTextField(12);
    private final JTextArea resultsArea = new JTextArea();

    /**
     * Creates the date search form and results area.
     */
    public RoomSearch() {
        setTitle("Available Room Search");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        Employee employee = SessionManager.getEmployee();
        JLabel employeeLabel = new JLabel(employee == null
                ? "Employee session required"
                : "Signed in as " + employee.getFullName());
        employeeLabel.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        searchPanel.add(new JLabel("Check-in (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        searchPanel.add(checkInField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        searchPanel.add(new JLabel("Check-out (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        searchPanel.add(checkOutField, gbc);

        JButton searchButton = new JButton("Search Available Rooms");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        searchPanel.add(searchButton, gbc);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(employeeLabel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        resultsArea.setEditable(false);
        resultsArea.setMargin(new Insets(8, 8, 8, 8));
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        searchButton.addActionListener(event -> searchAvailableRooms());
        checkOutField.addActionListener(event -> searchAvailableRooms());
    }

    /**
     * Validates the entered date range and displays rooms available for the complete stay.
     */
    private void searchAvailableRooms() {
        if (SessionManager.getEmployee() == null) {
            showError("Sign in as an employee before searching room availability.");
            return;
        }

        resultsArea.setText("");
        try {
            LocalDate checkIn = LocalDate.parse(checkInField.getText().trim());
            LocalDate checkOut = LocalDate.parse(checkOutField.getText().trim());
            if (!checkOut.isAfter(checkIn)) {
                showError("Check-out date must be after check-in date.");
                return;
            }

            List<Room> availableRooms = roomDAO.getAvailableList(checkIn, checkOut);
            if (availableRooms.isEmpty()) {
                resultsArea.setText("No rooms are available for the selected dates.");
                return;
            }

            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            StringBuilder output = new StringBuilder("Available rooms from ")
                    .append(checkIn).append(" to ").append(checkOut)
                    .append(" (").append(nights).append(" night(s)):\n\n");
            for (Room room : availableRooms) {
                output.append("Room ").append(room.getRoomNum())
                        .append(" | $").append(String.format("%.2f", room.getRoomPrice()))
                        .append(" per night\n");
            }
            resultsArea.setText(output.toString());
            resultsArea.setCaretPosition(0);
        } catch (DateTimeParseException ex) {
            showError("Enter both dates using YYYY-MM-DD.");
        } catch (SQLException ex) {
            showError("Unable to search room availability: " + ex.getMessage());
        }
    }

    /**
     * Displays a room-search error to the user
     *
     * @param message error detail to display
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Room Search Error", JOptionPane.ERROR_MESSAGE);
    }
}
