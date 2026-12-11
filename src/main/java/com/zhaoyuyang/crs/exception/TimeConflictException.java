package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * TimeConflictException class.
 * Represents a business exception where time conflict.
 */
public class TimeConflictException extends BusinessException {

    /**
     * Default constructor.
     */
    public TimeConflictException() {
        super("Time conflict.");
    }

    /**
     * Constructor with a message.
     *
     * @param message the exception message
     */
    public TimeConflictException(String message) {
        super(message);
    }
}
