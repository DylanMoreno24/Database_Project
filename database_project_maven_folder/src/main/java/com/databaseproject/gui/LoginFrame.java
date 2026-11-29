package com.databaseproject.gui;

import com.databaseproject.Employee;
import com.databaseproject.EmployeeDAO;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField txtID;
    private JPasswordField txtPassword;
    private EmployeeDAO employeeDAO;

    public LoginFrame() {
        employeeDAO = new EmployeeDAO();
        setTitle("Hotel Management - Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Employee ID:"));
        txtID = new JTextField();
        add(txtID);

        add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        add(txtPassword);

        JButton btnLogin = new JButton("Login");
        add(btnLogin);

        JButton btnExit = new JButton("Exit");
        add(btnExit);

        btnLogin.addActionListener(e -> handleLogin());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void handleLogin() {
        try {
            int id = Integer.parseInt(txtID.getText());
            String pass = new String(txtPassword.getPassword());

            Employee emp = employeeDAO.login(id, pass);
            if (emp != null) {
                // Save the employee to the session so other menus can see who logged in
                SessionManager.setEmployee(emp);
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new MainFrame().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID or password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a numeric ID.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database connection error.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
