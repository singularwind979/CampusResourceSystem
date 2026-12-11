package com.zhaoyuyang.crs.exception;

import com.zhaoyuyang.crs.exception.BusinessException;

/**
 * ParameterEmptyException class.
 * Represents a business exception where parameter is empty.
 */
public class ParameterEmptyException extends BusinessException {

    /**
     * Default constructor.
     */
    public ParameterEmptyException() {
        super("Parameter is empty.");
    }

    /**
     * Constructor with a message.
     *
     * @param message the exception message
     */
    public ParameterEmptyException(String message) {
        super(message);
    }
}
