package com.zhaoyuyang.crs.exception;

/**
 * BusinessException class.
 * Represents business exceptions that occur in the system.
 */
public class BusinessException extends RuntimeException {
    /**
     * Default constructor.
     */
    public BusinessException() {
        super("Business exception.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public BusinessException(String message) {
        super(message);
    }
}
