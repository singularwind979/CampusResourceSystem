package com.zhaoyuyang.crs.menu;

import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserRole;
import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.manager.UserManager;
import com.zhaoyuyang.crs.util.PromptUtil;

/**
 * Main menu class for the Campus Resource System (CRS).
 * This class handles the initial login and registration flow.
 */
public class MainMenu {
    /**
     * Private constructor to prevent instantiation.
     */
    private MainMenu() {
    }

    /**
     * Main menu options.
     */
    private static final String MAIN_MENU =
        "0. Exit\n" +
        "1. Login\n" +
        "2. Register\n";

    /**
     * Main menu.
     */
    public static void mainMenu() {
        System.out.println("Main Menu:");
        while (true) {
            try {
                int choice = getValidChoiceInput();
                switch (choice) {
                    case 0:
                        return;
                    case 1:
                        loginMenu();
                        break;
                    case 2:
                        registerMenu();
                        break;
                }
            } catch (BusinessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Login menu.
     */
    public static void loginMenu() {
        System.out.println("Login Menu:");
        Result<User> result = UserManager.login(
                getValidUsernameInput(),
                getValidPasswordInput());
        User user = result.getData();
        System.out.println(result.getMessage() + " Welcome " + user.getUsername() + ".");
        if (UserManager.isAdmin(user)) {
            AdminMenu.adminMenu(user);
        } else if (UserManager.isStudent(user)) {
            StudentMenu.studentMenu(user);
        }
    }

    /**
     * Register menu.
     */
    public static void registerMenu() {
        System.out.println("Register Menu:");
        Result<User> result = UserManager.register(
                getValidUsernameInput(),
                PromptUtil.promptEnum("Please enter your role: ", UserRole.class),
                getValidPasswordInput());
        User newUser = result.getData();
        System.out.println(result.getMessage() + " Welcome " + newUser.getUsername() + ".");
    }

    /**
     * Get a valid username input from the user.
     * @return valid username
     */
    private static String getValidUsernameInput() {
        String username;
        while (true) {
            username = PromptUtil.prompt("Please enter your username: ");
            if (UserManager.isValidUsername(username)) {
                return username;
            }
            System.out.println("Invalid username.");
        }
    }

    /**
     * Get a valid password input from the user.
     * @return valid password
     */
    private static String getValidPasswordInput() {
        String password;
        while (true) {
            password = PromptUtil.prompt("Please enter your password: ");
            if (UserManager.isValidPassword(password)) {
                return password;
            }
            System.out.println("Invalid password.");
        }
    }

    /**
     * Get a valid choice input from the user.
     *
     * @return the valid choice
     */
    private static int getValidChoiceInput() {
        while (true) {
            int choice = PromptUtil.promptInt(MainMenu.MAIN_MENU + "Please enter your choice: ");
            if (choice >= 0 && choice <= 2) {
                return choice;
            }
            System.out.println("Invalid choice. Please enter between 0 and " + 2 + ".");
        }
    }
}