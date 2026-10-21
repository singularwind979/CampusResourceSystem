package com.zhaoyuyang.crs;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.util.UserSerializer;
import com.zhaoyuyang.crs.util.FileUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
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

    /** Singleton Scanner for handling System.in. */
    private static final Scanner scanner = new Scanner(System.in);

    /** User data path. */
    private static final Path USER_PATH = Paths.get("data/user.txt");

    /** User accounts. */
    private static final List<User> users = FileUtil.loadAllData(USER_PATH, UserSerializer.INSTANCE);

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
     * A username exists if the username is in the users' collection.
     * @param username the username to check
     * @return boolean true if the username exists, false otherwise
     */
    private static boolean isExistUsername(String username) {
        return users.stream()
                .anyMatch(user ->
                        Objects.equals(user.getUsername(), username));
    }

    /**
     * Check if the account is correct.
     * An account is correct if the username and password match the account in the users' collection.
     * @param username the username to check
     * @param password the password to check
     * @return boolean true if the account is correct, false otherwise
     */
    private static boolean isCorrectAccount(String username, String password) {
        return users.stream()
                .anyMatch(user ->
                        Objects.equals(user.getUsername(), username)
                        && Objects.equals(user.getPassword(), password));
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

        // --- Login username ---
        String username = getValidUsernameInput();
        if(!isExistUsername(username)) {
            System.out.println("Username not found.");
            return;
        }

        // --- Login password ---
        String password = getValidPasswordInput();
        if(!isCorrectAccount(username, password)) {
            System.out.println("Password not match username.");
            return;
        }

        // --- Login successful ---
        System.out.println("Password match username.");
        System.out.println("Login successful.");
        System.out.println("User information: " + users.stream()
                .filter(user -> Objects.equals(user.getUsername(), username))
                .findFirst()
                .orElse(null));
    }

    /**
     * Register the user.
     * Prompt the user for a valid username and password.
     * If the username already exists, the user is informed of the error.
     * If not, the user is registered and the User object is stored in the users' collection.
     */
    private static void register() {
        System.out.println("Register: please enter your username and password.");

        // --- Register username ---
        String username = getValidUsernameInput();
        if(isExistUsername(username)) {
            System.out.println("Username already exists.");
            return;
        }

        // --- Register password ---
        String password = getValidPasswordInput();
        User newUser = new User(username, password, "student", LocalDateTime.now());
        users.add(newUser);
        FileUtil.saveData(USER_PATH, newUser, UserSerializer.INSTANCE);

        // --- Register successful ---
        System.out.println("Username and password are valid.");
        System.out.println("Register successful.");
        System.out.println("User information: " + newUser);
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