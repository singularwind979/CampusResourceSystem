package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * ResourceAlreadyExistsException class.
 * Represents a business exception where resource already exists.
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
     *
     * @param message the exception message
     */
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }
}
