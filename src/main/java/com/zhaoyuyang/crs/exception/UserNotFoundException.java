package com.zhaoyuyang.crs.exception;

/**
 * UserNotFoundException class.
 * Represents a business exception where the user cannot be found.
 */
public class UserNotFoundException extends BusinessException {
    /**
     * Default constructor.
     */
    public UserNotFoundException() {
        super("User not found.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public UserNotFoundException(String message) {
        super(message);
    }
}
