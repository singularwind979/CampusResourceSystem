package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.exception.ParameterEmptyException;

/**
 * Static argument-validation helpers used by services and controllers.
 * Throws {@link ParameterEmptyException} on invalid input.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    /**
     * Throws ParameterEmptyException if obj is null.
     *
     * @param obj the object to check
     * @param fieldName the name of the field or parameter
     * @throws ParameterEmptyException if obj is null
     */
    public static void requireNonNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ParameterEmptyException(fieldName + " cannot be null");
        }
    }

    /**
     * Throws ParameterEmptyException if value is null, empty, or only whitespace.
     *
     * @param value the string to check
     * @param fieldName the name of the field or parameter
     * @throws ParameterEmptyException if value is null, empty, or only whitespace
     */
    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ParameterEmptyException(fieldName + " cannot be empty");
        }
    }

    /**
     * Throws ParameterEmptyException if value is zero or negative.
     *
     * @param value the integer to check
     * @param fieldName the name of the field or parameter
     * @throws ParameterEmptyException if value is zero or negative
     */
    public static void requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ParameterEmptyException(fieldName + " must be positive");
        }
    }
}