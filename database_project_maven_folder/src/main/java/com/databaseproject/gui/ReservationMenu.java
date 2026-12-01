package com.databaseproject.gui;

import com.databaseproject.Customer;
import com.databaseproject.CustomerDAO;
import com.databaseproject.Reservation;
import com.databaseproject.ReservationDAO;
import com.databaseproject.Room;
import com.databaseproject.RoomDAO;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing form for creating a customer reservation.
 *
 * Customers and rooms are loaded from the database when the window opens, a reservation is saved for the signed-in employee after validating the dates and confirming that the selected room is still available.
 */
public class ReservationMenu extends JFrame {
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final List<Customer> customers = new ArrayList<>();
    private final List<Room> rooms = new ArrayList<>();

    private final JComboBox<String> customerPicker = new JComboBox<>();
    private final JComboBox<String> roomPicker = new JComboBox<>();
    private final JTextField checkInField = new JTextField("YYYY-MM-DD");
    private final JTextField checkOutField = new JTextField("YYYY-MM-DD");

    /**
     * Builds the reservation form and loads the available customer and room choices
     */
    public ReservationMenu() {
        setTitle("Add Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(480, 300);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.add(new JLabel("Customer:"));
        form.add(customerPicker);
        form.add(new JLabel("Room:"));
        form.add(roomPicker);
        form.add(new JLabel("Check-in date:"));
        form.add(checkInField);
        form.add(new JLabel("Check-out date:"));
        form.add(checkOutField);

        JButton addButton = new JButton("Add Reservation");
        form.add(new JLabel("Dates must use YYYY-MM-DD."));
        form.add(addButton);
        add(form, BorderLayout.CENTER);

        addButton.addActionListener(event -> addReservation());
        loadCustomersAndRooms();
    }

    /**
     * Loads customers and rooms into their respective form selectors.
     */
    private void loadCustomersAndRooms() {
        try {
            customers.clear();
            customers.addAll(customerDAO.searchByName(""));
            customerPicker.removeAllItems();
            for (Customer customer : customers) {
                customerPicker.addItem(customer.getCustomerID() + " | "
                        + customer.getFirstName() + " " + customer.getLastName());
            }

            rooms.clear();
            rooms.addAll(roomDAO.getAllRooms());
            roomPicker.removeAllItems();
            for (Room room : rooms) {
                roomPicker.addItem("Room " + room.getRoomNum() + " | $"
                        + String.format("%.2f", room.getRoomPrice()) + " per night");
            }
        } catch (SQLException ex) {
            showError("Unable to load customers and rooms: " + ex.getMessage());
        }
    }

    /**
     * Validates form and saves a reservation for the current employee, total price is calculated from the room's nightly rate and stay duration
     */
    private void addReservation() {
        int customerIndex = customerPicker.getSelectedIndex();
        int roomIndex = roomPicker.getSelectedIndex();
        if (customerIndex < 0 || roomIndex < 0) {
            showError("Select a customer and a room before adding a reservation.");
            return;
        }

        if (SessionManager.getEmployee() == null) {
            showError("No employee is signed in. Sign in before adding a reservation.");
            return;
        }

        try {
            LocalDate checkIn = LocalDate.parse(checkInField.getText().trim());
            LocalDate checkOut = LocalDate.parse(checkOutField.getText().trim());
            if (!checkOut.isAfter(checkIn)) {
                showError("Check-out date must be after check-in date.");
                return;
            }

            Room selectedRoom = rooms.get(roomIndex);
            boolean available = roomDAO.getAvailableList(checkIn, checkOut).stream()
                    .anyMatch(room -> room.getRoomNum() == selectedRoom.getRoomNum());
            if (!available) {
                showError("That room is already reserved for the selected dates.");
                return;
            }

            Customer selectedCustomer = customers.get(customerIndex);
            long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalPrice = selectedRoom.getRoomPrice() * nights;
            Reservation reservation = new Reservation(
                    0,
                    SessionManager.getEmployee().getEmpID(),
                    selectedCustomer.getCustomerID(),
                    selectedRoom.getRoomNum(),
                    java.sql.Date.valueOf(checkIn),
                    java.sql.Date.valueOf(checkOut),
                    totalPrice);

            if (reservationDAO.addReservation(reservation)) {
                JOptionPane.showMessageDialog(this,
                        "Reservation added successfully. Total: $" + String.format("%.2f", totalPrice));
                checkInField.setText("");
                checkOutField.setText("");
            } else {
                showError("The reservation was not added.");
            }
        } catch (DateTimeParseException ex) {
            showError("Enter both dates using YYYY-MM-DD.");
        } catch (SQLException ex) {
            showError("Unable to add reservation: " + ex.getMessage());
        }
    }

    /**
     * Displays a reservation-related error to the user
     *
     * @param message error detail to display
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Reservation Error", JOptionPane.ERROR_MESSAGE);
    }
}
