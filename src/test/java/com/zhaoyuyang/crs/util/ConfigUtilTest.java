package com.zhaoyuyang.crs.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ConfigUtilTest {

    @Test
    public void getPropertyReadsConfiguredValueAndReturnsNullForAbsentKey() {
        assertEquals("file", ConfigUtil.getProperty(ConfigUtil.STORAGE_TYPE_KEY));
        assertNull(ConfigUtil.getProperty("nonexistent.key.for.test"));
    }

    @Test
    public void getPropertyWithDefaultFallsBackWhenKeyAbsent() {
        assertEquals("fallback", ConfigUtil.getProperty("nonexistent.key.for.test", "fallback"));
    }
}