package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * UserNotFoundException class.
 * Represents a business exception where user not found.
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
     *
     * @param message the exception message
     */
    public UserNotFoundException(String message) {
        super(message);
    }
}
