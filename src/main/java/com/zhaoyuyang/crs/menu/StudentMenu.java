package com.zhaoyuyang.crs.menu;

import com.zhaoyuyang.crs.entity.ResourceStatus;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.manager.ResourceManager;
import com.zhaoyuyang.crs.util.PromptUtil;

/**
 * Student menu class for the Campus Resource System (CRS).
 * This class handles the student menu after successful login.
 */
public class StudentMenu {
    /**
     * Private constructor to prevent instantiation.
     */
    private StudentMenu() {
    }

    /**
     * Student menu options.
     */
    private static final String STUDENT_MENU =
            "0. Exit\n" +
            "1. List All Available Resources\n";

    /**
     * Student menu.
     */
    public static void studentMenu(User user) {
        System.out.println("Student Menu:");
        while (true) {
            try {
                int choice = getValidChoiceInput(STUDENT_MENU, 1);
                switch (choice) {
                    case 0:
                        return;
                    case 1:
                        listAllAvailableResourcesMenu();
                        break;
                }
            } catch (BusinessException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * List all available resources sub-menu.
     */
    private static void listAllAvailableResourcesMenu() {
        System.out.println("List All Available Resources Menu:");
        ResourceManager.getAllResourcesByStatus(ResourceStatus.AVAILABLE)
                .getData()
                .forEach(System.out::println);
        System.out.println("List all available resources completed.");
    }
/**
     * Get a valid choice input from the user.
     * @param menu the menu to display
     * @param maxChoice the maximum valid choice
     * @return the valid choice
     */
    private static int getValidChoiceInput(String menu, int maxChoice) {
        while (true) {
            int choice = PromptUtil.promptInt(menu + "Please enter your choice: ");
            if (choice >= 0 && choice <= maxChoice) {
                return choice;
            }
            System.out.println("Invalid choice. Please enter between 0 and " + maxChoice + ".");
        }
    }
}