package com.zhaoyuyang.crs.view.console.menu;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.util.PromptUtil;
import com.zhaoyuyang.crs.controller.UserController;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;

/**
 * Main entry view for the Campus Resource System (CRS).
 * Handles initial login and registration flow.
 */
public class MainMenu {

    private MainMenu() {
    }

    private static final String MAIN_MENU =
        "0. Exit\n" +
        "1. Login\n" +
        "2. Register\n";

    /**
     * Displays the main menu and dispatches to log in or register submenus.
     * Exits when the user chooses option 0.
     */
    public static void mainMenu() {
        System.out.println("Main Menu:");
        while (true) {
            try {
                int choice = PromptUtil.promptInt(MAIN_MENU + "Please enter your choice: ", 0, 2);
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
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Prompts for username/password, calls {@link UserController#login},
     * and dispatches to the role-specific submenu (admin or student).
     */
    public static void loginMenu() {
        System.out.println("Login Menu:");
        Result<User> result = UserController.login(
                PromptUtil.promptValid("Please enter your username: ", UserController::isValidUsername, "Invalid username."),
                PromptUtil.promptValid("Please enter your password: ", UserController::isValidPassword, "Invalid password."));
        if (result.isFail()) {
            System.out.println(result.getMessage());
            return;
        }
        User user = result.getData();
        System.out.println(result.getMessage() + " Welcome " + user.getUsername() + ".");
        if (UserController.isAdmin(user)) {
            AdminMenu.adminMenu(user);
        } else if (UserController.isStudent(user)) {
            StudentMenu.studentMenu(user);
        }
    }

    /**
     * Prompts for username, role, and password, then calls {@link UserController#register}
     * to create a new account.
     */
    public static void registerMenu() {
        System.out.println("Register Menu:");
        Result<User> result = UserController.register(
                PromptUtil.promptValid("Please enter your username: ", UserController::isValidUsername, "Invalid username."),
                PromptUtil.promptEnum("Please enter your role: ", UserRole.class),
                PromptUtil.promptValid("Please enter your password: ", UserController::isValidPassword, "Invalid password."));
        if (result.isFail()) {
            System.out.println(result.getMessage());
            return;
        }
        User newUser = result.getData();
        System.out.println(result.getMessage() + " Welcome " + newUser.getUsername() + ".");
    }
}