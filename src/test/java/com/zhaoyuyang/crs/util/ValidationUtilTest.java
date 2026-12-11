package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import org.junit.Test;

public class ValidationUtilTest {

    @Test
    public void requireNonNullAcceptsNonNull() {
        ValidationUtil.requireNonNull("x", "field");
    }

    @Test(expected = ParameterEmptyException.class)
    public void requireNonNullRejectsNull() {
        ValidationUtil.requireNonNull(null, "field");
    }

    @Test
    public void requireNonBlankAcceptsText() {
        ValidationUtil.requireNonBlank("x", "field");
    }

    @Test(expected = ParameterEmptyException.class)
    public void requireNonBlankRejectsNull() {
        ValidationUtil.requireNonBlank(null, "field");
    }

    @Test(expected = ParameterEmptyException.class)
    public void requireNonBlankRejectsEmpty() {
        ValidationUtil.requireNonBlank("", "field");
    }

    @Test(expected = ParameterEmptyException.class)
    public void requireNonBlankRejectsWhitespaceOnly() {
        ValidationUtil.requireNonBlank("   ", "field");
    }

    @Test
    public void requirePositiveAcceptsPositive() {
        ValidationUtil.requirePositive(1, "field");
    }

    @Test(expected = ParameterEmptyException.class)
    public void requirePositiveRejectsZero() {
        ValidationUtil.requirePositive(0, "field");
    }

    @Test(expected = ParameterEmptyException.class)
    public void requirePositiveRejectsNegative() {
        ValidationUtil.requirePositive(-1, "field");
    }
}