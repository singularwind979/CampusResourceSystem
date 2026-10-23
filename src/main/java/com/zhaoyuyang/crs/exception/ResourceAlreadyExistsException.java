package com.zhaoyuyang.crs.exception;

/**
 * ResourceAlreadyExistsException class.
 * Represents a business exception where a resource already exists.
 */
public class ResourceAlreadyExistsException extends BusinessException {
    /**
     * Default constructor.
     */
    public ResourceAlreadyExistsException() {
        super("Resource already exists.");
    }

    /**
     * Constructor with a message.
     * @param message The message to include in the exception.
     */
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
