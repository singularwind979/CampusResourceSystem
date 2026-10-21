package com.zhaoyuyang.crs.exception;

/**
 * UserAlreadyExistsException class.
 * Represents a business exception where a user already exists in the system.
 */
public class UserAlreadyExistsException extends BusinessException {
    /**
     * Default constructor.
     */
    public UserAlreadyExistsException() {
        super("User already exists.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
