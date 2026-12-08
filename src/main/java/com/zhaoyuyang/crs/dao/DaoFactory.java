package com.zhaoyuyang.crs.dao;

/**
 * Simple factory that produces DAO singleton instances.
 * Each method returns the corresponding static-inner-class singleton DAO.
 * Centralises DAO creation so service layers depend on the factory
 * rather than referencing DAO constants directly.
 */
public class DaoFactory {

    private DaoFactory() {
    }

    /**
     * Returns the singleton {@link UserDao}.
     * @return UserDao instance
     */
    public static UserDao getUserDao() {
        return UserDao.getInstance();
    }

    /**
     * Returns the singleton {@link ResourceDao}.
     * @return ResourceDao instance
     */
    public static ResourceDao getResourceDao() {
        return ResourceDao.getInstance();
    }

    /**
     * Returns the singleton {@link ReserveRecordDao}.
     * @return ReserveRecordDao instance
     */
    public static ReserveRecordDao getReserveRecordDao() {
        return ReserveRecordDao.getInstance();
    }

    /**
     * Returns the singleton {@link OperationLogDao}.
     * @return OperationLogDao instance
     */
    public static OperationLogDao getOperationLogDao() {
        return OperationLogDao.getInstance();
    }
}