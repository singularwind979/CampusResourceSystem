package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * UserAlreadyExistsException class.
 * Represents a business exception where user already exists.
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
     *
     * @param message the exception message
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
