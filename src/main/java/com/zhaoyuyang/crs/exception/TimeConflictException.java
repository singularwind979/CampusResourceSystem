package com.zhaoyuyang.crs.exception;

/**
 * TimeConflictException.
 * Thrown when a reservation request conflicts with an existing approved reservation
 * for the same resource and overlapping time range.
 */
public class TimeConflictException extends BusinessException {
    /**
     * Default constructor.
     */
    public TimeConflictException() {
        super("Time conflict.");
    }

    /**
     * Constructs a new TimeConflictException with the specified message.
     *
     * @param message the detail message
     */
    public TimeConflictException(String message) {
        super(message);
    }
}