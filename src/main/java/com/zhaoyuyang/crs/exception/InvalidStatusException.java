package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * InvalidStatusException class.
 * Represents a business exception where invalid status.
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
     *
     * @param message the exception message
     */
    public InvalidStatusException(String message) {
        super(message);
    }
}
