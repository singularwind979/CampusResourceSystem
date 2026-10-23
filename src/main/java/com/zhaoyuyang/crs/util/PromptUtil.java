package com.zhaoyuyang.crs.util;

import java.util.Scanner;

/**
 * PromptUtil class provides utility methods for console input prompting.
 * It handles prompting, parsing and validating user input.
 */
public final class PromptUtil {
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Private constructor to prevent instantiation.
     */
    private PromptUtil() {
    }

    /**
     * Prompt the user for input.
     * @param message the message to display
     * @return the user's input, trimmed of leading and trailing whitespace
     */
    public static String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    /**
     * Prompt the user for an integer input.
     * @param message the message to display
     * @return the user's input, trimmed of leading and trailing whitespace, parsed as an integer
     */
    public static int promptInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(prompt(message));
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }

    /**
     * Prompt the user for an enum input.
     * @param message the message to display
     * @param enumType the enum type to parse
     * @return the user's input, trimmed of leading and trailing whitespace, parsed as an enum value
     */
    public static <T extends Enum<T>> T promptEnum(String message, Class<T> enumType) {
        while (true) {
            try {
                return Enum.valueOf(enumType, prompt(message).toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input. Please enter a valid enum value.");
            }
        }
    }
}