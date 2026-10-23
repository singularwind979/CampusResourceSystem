package com.zhaoyuyang.crs.exception;

/**
 * PermissionDeniedException class.
 * Represents a business exception where a permission is denied.
 */
public class PermissionDeniedException extends BusinessException {
    /**
     * Default constructor.
     */
    public PermissionDeniedException() {
        super("Permission denied.");
    }

    /**
     * Constructor with a message.
     * @param message the exception message
     */
    public PermissionDeniedException(String message) {
        super(message);
    }
}