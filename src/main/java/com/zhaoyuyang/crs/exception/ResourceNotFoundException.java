package com.zhaoyuyang.crs.exception;

/**
 * ResourceNotFoundException class.
 * Represents a business exception where a resource cannot be found.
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
     * @param message The message to include in the exception.
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
