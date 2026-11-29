package com.databaseproject.gui;

import com.databaseproject.Employee;

/**
 * Holds the session state for the currently logged-in employee.
 * This allows other menus (like Reservation) to know who is performing the action.
 */
public class SessionManager {
    private static Employee loggedInEmployee;

    public static void setEmployee(Employee emp) {
        loggedInEmployee = emp;
    }

    public static Employee getEmployee() {
        return loggedInEmployee;
    }
}
