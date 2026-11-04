package com.zhaoyuyang.crs.exception;

/**
 * InvalidTimeException class.
 * Represents a business exception where a time range is invalid.
 */
public class InvalidTimeException extends BusinessException {
    /**
     * Default constructor.
     */
    public InvalidTimeException() {
        super("Invalid time.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public InvalidTimeException(String message) {
        super(message);
    }
}