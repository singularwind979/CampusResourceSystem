package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.util.ConfigUtil;

/**
 * Simple factory that produces DAO singletons.
 * The concrete implementation for each business DAO is selected according to the
 * {@code storageType} configured in {@code application.properties}:
 * <ul>
 *   <li>{@code file} (default) -> the {@code File*Dao} implementations</li>
 *   <li>{@code db}            -> the {@code DB*Dao} implementations (JDBC)</li>
 * </ul>
 * Service layers depend only on the DAO interfaces returned here, so switching the
 * storage backend requires no service-layer changes (open/closed principle).
 */
public class DaoFactory {

    private static final String DEFAULT_STORAGE_TYPE = "file";
    private static final String STORAGE_TYPE = resolveStorageType();

    private DaoFactory() {
    }

    private static String resolveStorageType() {
        String value = ConfigUtil.getProperty(ConfigUtil.STORAGE_TYPE_KEY, DEFAULT_STORAGE_TYPE);
        String normalized = value == null ? "" : value.trim().toLowerCase();
        if (!"file".equals(normalized) && !"db".equals(normalized)) {
            System.err.println("Invalid storageType='" + value + "'; defaulting to " + DEFAULT_STORAGE_TYPE);
            return DEFAULT_STORAGE_TYPE;
        }
        return normalized;
    }

    private static boolean isDbStorage() {
        return "db".equals(STORAGE_TYPE);
    }

    /**
     * Returns the configured {@link UserDao} implementation.
     *
     * @return a UserDao instance
     */
    public static UserDao getUserDao() {
        return isDbStorage() ? DBUserDao.getInstance() : FileUserDao.getInstance();
    }

    /**
     * Returns the configured {@link ResourceDao} implementation.
     *
     * @return a ResourceDao instance
     */
    public static ResourceDao getResourceDao() {
        return isDbStorage() ? DBResourceDao.getInstance() : FileResourceDao.getInstance();
    }

    /**
     * Returns the configured {@link ReserveRecordDao} implementation.
     *
     * @return a ReserveRecordDao instance
     */
    public static ReserveRecordDao getReserveRecordDao() {
        return isDbStorage() ? DBReserveRecordDao.getInstance() : FileReserveRecordDao.getInstance();
    }

    /**
     * Returns the singleton {@link OperationLogDao}.
     * Operation logs use append-only text storage and are not part of the
     * file/db storage switch.
     *
     * @return OperationLogDao instance
     */
    public static OperationLogDao getOperationLogDao() {
        return OperationLogDao.getInstance();
    }
}