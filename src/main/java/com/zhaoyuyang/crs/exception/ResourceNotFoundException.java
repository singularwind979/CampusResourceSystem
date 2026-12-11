package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * ResourceNotFoundException class.
 * Represents a business exception where resource not found.
 */
public class ResourceNotFoundException extends BusinessException {

    /**
     * Default constructor.
     */
    public ResourceNotFoundException() {
        super("Resource not found.");
    }

    /**
     * Constructor with a message.
     *
     * @param message the exception message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
