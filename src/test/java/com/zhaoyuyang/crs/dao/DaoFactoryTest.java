package com.zhaoyuyang.crs.dao;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class DaoFactoryTest {

    @Test
    public void fileStorageResolvesToFileImplementations() {
        assertTrue(DaoFactory.getUserDao() instanceof FileUserDao);
        assertTrue(DaoFactory.getResourceDao() instanceof FileResourceDao);
        assertTrue(DaoFactory.getReserveRecordDao() instanceof FileReserveRecordDao);
        assertNotNull(DaoFactory.getOperationLogDao());
    }

    @Test
    public void factoryReturnsSingletonInstances() {
        assertSame(DaoFactory.getUserDao(), DaoFactory.getUserDao());
        assertSame(DaoFactory.getResourceDao(), DaoFactory.getResourceDao());
        assertSame(DaoFactory.getReserveRecordDao(), DaoFactory.getReserveRecordDao());
        assertSame(DaoFactory.getOperationLogDao(), DaoFactory.getOperationLogDao());
    }
}