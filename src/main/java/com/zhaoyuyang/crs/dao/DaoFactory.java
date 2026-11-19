package com.zhaoyuyang.crs.dao;

/**
 * Simple factory that produces DAO singleton instances.
 * Each method returns the corresponding enum-singleton DAO.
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
        return UserDao.INSTANCE;
    }

    /**
     * Returns the singleton {@link ResourceDao}.
     * @return ResourceDao instance
     */
    public static ResourceDao getResourceDao() {
        return ResourceDao.INSTANCE;
    }

    /**
     * Returns the singleton {@link ReserveDao}.
     * @return ReserveDao instance
     */
    public static ReserveDao getReserveRecordDao() {
        return ReserveDao.INSTANCE;
    }
}