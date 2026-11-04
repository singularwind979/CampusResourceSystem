package com.zhaoyuyang.crs.exception;

/**
 * InvalidStatusException class.
 * Represents a business exception where an operation is performed in an invalid status.
 */
public class InvalidStatusException extends BusinessException {
    /**
     * Default constructor.
     */
    public InvalidStatusException() {
        super("Invalid status.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public InvalidStatusException(String message) {
        super(message);
    }
}