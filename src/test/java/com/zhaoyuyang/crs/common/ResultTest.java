package com.zhaoyuyang.crs.common;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ResultTest {

    @Test
    public void successWithDataCarriesDataAndDefaultMessage() {
        Result<Integer> result = Result.success(42);
        assertTrue(result.isSuccess());
        assertFalse(result.isFail());
        assertEquals(Integer.valueOf(42), result.getData());
        assertEquals("Operation successful", result.getMessage());
    }

    @Test
    public void successWithMessageAndData() {
        Result<Integer> result = Result.success("ok", 42);
        assertTrue(result.isSuccess());
        assertEquals(Integer.valueOf(42), result.getData());
        assertEquals("ok", result.getMessage());
    }

    @Test
    public void successWithMessageOnlyHasNoData() {
        Result<Void> result = Result.success("done");
        assertTrue(result.isSuccess());
        assertNull(result.getData());
        assertEquals("done", result.getMessage());
    }

    @Test
    public void failCarriesMessageAndNoData() {
        Result<Void> result = Result.fail("boom");
        assertFalse(result.isSuccess());
        assertTrue(result.isFail());
        assertNull(result.getData());
        assertEquals("boom", result.getMessage());
    }
}