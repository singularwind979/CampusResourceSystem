package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * PasswordMismatchException class.
 * Represents a business exception where password not match username.
 */
public class PasswordMismatchException extends BusinessException {

    /**
     * Default constructor.
     */
    public PasswordMismatchException() {
        super("Password not match username.");
    }

    /**
     * Constructor with a message.
     *
     * @param message the exception message
     */
    public PasswordMismatchException(String message) {
        super(message);
    }
}
