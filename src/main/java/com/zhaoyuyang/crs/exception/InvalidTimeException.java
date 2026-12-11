package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * InvalidTimeException class.
 * Represents a business exception where invalid time.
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
     *
     * @param message the exception message
     */
    public InvalidTimeException(String message) {
        super(message);
    }
}
