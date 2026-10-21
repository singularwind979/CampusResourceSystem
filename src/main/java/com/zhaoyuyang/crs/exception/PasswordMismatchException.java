package com.zhaoyuyang.crs.exception;

/**
 * PasswordMismatchException class.
 * Represents a business exception where the password does not match.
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
     * @param message the exception message
     */
    public PasswordMismatchException(String message) {
        super(message);
    }
}
