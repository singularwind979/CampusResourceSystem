package com.zhaoyuyang.crs.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Predicate;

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
     *
     * @param message the message to display
     * @return the user's input, trimmed of leading and trailing whitespace
     */
    public static String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    /**
     * Prompt the user for input and validate it using the given predicate.
     * Repeats until the input satisfies the validator.
     *
     * @param promptMessage the message to display
     * @param validator     the predicate to test the input against
     * @param errorMessage  the message to display when validation fails
     * @return the validated input
     */
    public static String promptValid(String promptMessage, Predicate<String> validator, String errorMessage) {
        while (true) {
            String input = prompt(promptMessage);
            if (validator.test(input)) {
                return input;
            }
            System.out.println(errorMessage);
        }
    }

    /**
     * Prompt the user for an integer input.
     *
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
     * Prompt the user for an integer input within [min, max].
     *
     * @param message the message to display
     * @param min     the inclusive lower bound
     * @param max     the inclusive upper bound
     * @return the user's input within the valid range
     */
    public static int promptInt(String message, int min, int max) {
        while (true) {
            int value = promptInt(message);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Invalid choice. Please enter between " + min + " and " + max + ".");
        }
    }

    /**
     * Prompt the user for an enum input.
     *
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

    /**
     * Prompt the user for a LocalDateTime in ISO format (yyyy-MM-ddTHH:mm).
     * Repeats until a valid date-time is entered.
     *
     * @param message the message to display
     * @return the parsed LocalDateTime
     */
    public static LocalDateTime promptDateTime(String message) {
        while (true) {
            try {
                return LocalDateTime.parse(prompt(message));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date-time. Please use format yyyy-MM-ddTHH:mm.");
            }
        }
    }
}