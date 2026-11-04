package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.exception.ParameterEmptyException;

/**
 * ValidationUtil class provides static helpers for validating method arguments.
 * Throws {@link ParameterEmptyException} when a required argument is null or blank.
 */
public final class ValidationUtil {

    /**
     * Private constructor to prevent instantiation.
     */
    private ValidationUtil() {
    }

    public static void requireNonNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ParameterEmptyException(fieldName + " cannot be null");
        }
    }

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isEmpty()) {
            throw new ParameterEmptyException(fieldName + " cannot be empty");
        }
    }
}