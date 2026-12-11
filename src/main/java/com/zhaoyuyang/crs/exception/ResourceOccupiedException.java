package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * ResourceOccupiedException class.
 * Represents a business exception where resource occupied.
 */
public class ResourceOccupiedException extends BusinessException {

    /**
     * Default constructor.
     */
    public ResourceOccupiedException() {
        super("Resource occupied.");
    }

    /**
     * Constructor with a message.
     *
     * @param message the exception message
     */
    public ResourceOccupiedException(String message) {
        super(message);
    }
}
