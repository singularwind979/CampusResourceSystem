package com.zhaoyuyang.crs;

import java.util.HashMap;
import java.util.Objects;
import java.util.Scanner;

/**
 * The entry point of the Campus Resource System (CRS).
 * This class bootstraps the application and handles the initial
 * authentication flow via a console-based login.
 */
public class SystemMain {

    /** System name displayed at startup. */
    private static final String SYSTEM_NAME = "Campus Resource System";

    /** Main menu options. */
   private static final String MENU = "0. Exit\n1. Login\n2. Register";

    /** User accounts. */
    private static final HashMap<String, String> users = new HashMap<>();

    /** Singleton Scanner for handling System.in. */
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Check if the password is valid.
     * A valid password must be not null and at least 6 characters long.
     * @param password the password to check
     * @return boolean true if the password is valid, false otherwise
     */
    private static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Check if the username is valid.
     * A valid username must be not null and at least 4 characters long.
     * @param username the username to check
     * @return boolean true if the username is valid, false otherwise
     */
    private static boolean isValidUsername(String username) {
        return username != null && username.length() >= 3;
    }

    /**
     * Check if the username exists.
     * A username exists if the username is in the users HashMap as a key.
     * @param username the username to check
     * @return boolean true if the username exists, false otherwise
     */
    private static boolean isExistUsername(String username) {
        return users.containsKey(username);
    }

    /**
     * Check if the account is correct.
     * An account is correct if the username and password match the account in the users HashMap.
     * @param username the username to check
     * @param password the password to check
     * @return boolean true if the account is correct, false otherwise
     */
    private static boolean isCorrectAccount(String username, String password) {
        return Objects.equals(users.get(username), password);
    }

    /**
     * Prompt the user for input.
     * @param message the message to display
     * @return the user's input, trimmed of leading and trailing whitespace
     */
    private static String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    /**
     * Prompt the user for a valid username.
     * @return the user's input, trimmed of leading and trailing whitespace
     */
    private static String getValidUsernameInput() {
        while (true) {
            String username = prompt("Enter username(at least 3 characters): ");
            if(isValidUsername(username)) {
                return username;
            }
            System.out.println("Username is invalid.");
        }
    }

    /**
     * Prompt the user for a valid password.
     * @return the user's input, trimmed of leading and trailing whitespace
     */
    private static String getValidPasswordInput() {
        while (true) {
            String password = prompt("Enter password(at least 6 characters): ");
            if(isValidPassword(password)) {
                return password;
            }
            System.out.println("Password is invalid.");
        }
    }

    /**
     * Login the user.
     * Prompt the user for a valid username and password.
     * If the username and password match, the user is logged in.
     * If not, the user is informed of the error.
     */
    private static void login() {
        System.out.println("Login: please enter your username and password.");

        String username = getValidUsernameInput();
        if(!isExistUsername(username)) {
            System.out.println("Username not found.");
            return;
        }

        String password = getValidPasswordInput();
        if(!isCorrectAccount(username, password)) {
            System.out.println("Password not match username.");
            return;
        }

        System.out.println("Password match username.");
        System.out.println("Login successful.");
    }
    /**
     * Register the user.
     * Prompt the user for a valid username and password.
     * If the username already exists, the user is informed of the error.
     * If not, the user is registered and the password is stored in the users HashMap.
     */
    private static void register() {
        System.out.println("Register: please enter your username and password.");

        String username = getValidUsernameInput();
        if(isExistUsername(username)) {
            System.out.println("Username already exists.");
            return;
        }

        String password = getValidPasswordInput();
        users.put(username, password);

        System.out.println("Username and password are valid.");
        System.out.println("Register successful.");
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        // --- Show system banner ---
        System.out.println("=====================================");
        System.out.println("This system is " + SYSTEM_NAME);
        System.out.println("=====================================");

        // --- Main menu loop ---
        while(true) {
            String choice = prompt("Menu:\n" + MENU + "\nPlease enter your choice: ");
            switch (choice) {
                case "0": return;
                case "1": login(); break;
                case "2": register(); break;
                default: System.out.println("Invalid choice.");
            }
        }
    }
}