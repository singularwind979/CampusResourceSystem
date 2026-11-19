package com.zhaoyuyang.crs.ui.console;

import com.zhaoyuyang.crs.entity.Result;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserRole;
import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.service.UserService;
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
        Result<User> result = UserService.INSTANCE.login(
                PromptUtil.promptValid("Please enter your username: ", UserService::isValidUsername, "Invalid username."),
                PromptUtil.promptValid("Please enter your password: ", UserService::isValidPassword, "Invalid password."));
        User user = result.getData();
        System.out.println(result.getMessage() + " Welcome " + user.getUsername() + ".");
        if (UserService.isAdmin(user)) {
            AdminMenu.adminMenu(user);
        } else if (UserService.isStudent(user)) {
            StudentMenu.studentMenu(user);
        }
    }

    /**
     * Register menu.
     */
    public static void registerMenu() {
        System.out.println("Register Menu:");
        Result<User> result = UserService.INSTANCE.register(
                PromptUtil.promptValid("Please enter your username: ", UserService::isValidUsername, "Invalid username."),
                PromptUtil.promptEnum("Please enter your role: ", UserRole.class),
                PromptUtil.promptValid("Please enter your password: ", UserService::isValidPassword, "Invalid password."));
        User newUser = result.getData();
        System.out.println(result.getMessage() + " Welcome " + newUser.getUsername() + ".");
    }
}