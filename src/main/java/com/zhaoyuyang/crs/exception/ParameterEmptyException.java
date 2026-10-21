package com.zhaoyuyang.crs.exception;

/**
 * ParameterEmptyException class.
 * Represents a business exception where a parameter is empty.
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
     * @param message the exception message
     */
    public ParameterEmptyException(String message) {
        super(message);
    }
}
