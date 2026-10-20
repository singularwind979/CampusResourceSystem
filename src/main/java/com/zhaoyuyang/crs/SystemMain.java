package com.zhaoyuyang.crs;

import java.util.Scanner;

/**
 * The entry point of the Campus Resource System (CRS).
 * This class bootstraps the application and handles the initial
 * authentication flow via a console-based login.
 */
public class SystemMain {

    /** System name displayed at startup. */
    private static final String SYSTEM_NAME = "Campus Resource System";

    /** Testing admin account username. */
    private static final String ADMIN_USERNAME = "admin";

    /** Testing admin account password. */
    private static final String ADMIN_PASSWORD = "123456";

    /** Testing regular-user account username. */
    private static final String STUDENT_USERNAME = "student";

    /** Testing regular-user account password. */
    private static final String USER_PASSWORD = "123456";

    /**
     * Application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        // try-with-resources ensures the Scanner is closed after use,
        // preventing handle leaks on the console I/O stream.
        try (Scanner scanner = new Scanner(System.in)) {

            // --- Show system banner ---
            System.out.println("This system is " + SYSTEM_NAME);
            System.out.println("Please login to continue.");

            // --- Collect username and password from the console ---
            System.out.print("Username please:");
            String username = scanner.nextLine().trim();
            System.out.print("Password please:");
            String password = scanner.nextLine().trim();

            // --- Validate username and password against test accounts ---
            if (ADMIN_USERNAME.equals(username)
                    && ADMIN_PASSWORD.equals(password)) {
                System.out.println("Welcome, admin!");
            } else if (STUDENT_USERNAME.equals(username)
                    && USER_PASSWORD.equals(password)) {
                System.out.println("Welcome, student!");
            } else {
                System.out.println("Login failed.");
            }
        }
    }
}
