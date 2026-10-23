package com.zhaoyuyang.crs.exception;

/**
 * Thrown when an operation is attempted on an occupied resource.
 */
public class ResourceOccupiedException extends BusinessException {
    /**
     * Default constructor.
     */
    public ResourceOccupiedException() {
        super("Resource occupied exception.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public ResourceOccupiedException(String message) {
        super(message);
    }
}