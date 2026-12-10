package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.util.ConfigUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Base class for JDBC-backed {@link Dao} implementations. Absorbs the
 * connection acquisition, one-time schema creation and the transactional
 * "delete all + batch insert" flush skeleton shared by every DB-backed DAO.
 * <p>
 * To stay compatible with the service-layer contract ("fetch an entity
 * reference, mutate its fields, then call {@code saveAll()}"), an in-memory
 * cache is loaded once at construction and rewritten to the database on every
 * {@code saveAll}. If the database is unreachable, the cache starts empty and
 * {@code saveAll} logs a warning but does not throw, so the process never
 * crashes.
 *
 * @param <T> the entity type managed by this DAO
 */
public abstract class AbstractDBDao<T> implements Dao<T> {

    private static final String URL = ConfigUtil.getProperty(ConfigUtil.DB_URL_KEY);
    private static final String USER = ConfigUtil.getProperty(ConfigUtil.DB_USERNAME_KEY);
    private static final String PASSWORD = ConfigUtil.getProperty(ConfigUtil.DB_PASSWORD_KEY);

    private static volatile boolean schemaInitialized = false;
    private static final Object SCHEMA_LOCK = new Object();

    private final List<T> cache;

    protected AbstractDBDao() {
        this.cache = new ArrayList<>();
        loadFromDb();
    }

    /* ---- Hooks supplied by subclasses ---- */

    protected abstract Integer idOf(T entity);

    protected abstract String loadSql();

    protected abstract String deleteSql();

    protected abstract String insertSql();

    protected abstract T mapRow(ResultSet rs) throws SQLException;

    protected abstract void bindInsert(PreparedStatement ps, T entity) throws SQLException;

    protected abstract String cacheLabel();

    protected final List<T> cache() {
        return cache;
    }

    /* ---- Load ---- */

    private void loadFromDb() {
        if (!isConfigured()) {
            System.err.println("[" + cacheLabel() + "] db.url not configured; cache starts empty.");
            return;
        }
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(loadSql());
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cache.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[" + cacheLabel() + "] failed to load from DB (" + e.getMessage()
                    + "); cache starts empty, changes will not persist until DB is reachable.");
        }
    }

    /* ---- PK-CRUD (Dao<T>) ---- */

    @Override
    public List<T> findAll() {
        synchronized (cache) {
            return new ArrayList<>(cache);
        }
    }

    @Override
    public Optional<T> findById(int id) {
        synchronized (cache) {
            return cache.stream()
                    .filter(e -> Objects.equals(idOf(e), id))
                    .findFirst();
        }
    }

    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    @Override
    public void add(T entity) {
        synchronized (cache) {
            cache.add(entity);
        }
    }

    @Override
    public void removeById(int id) {
        synchronized (cache) {
            cache.removeIf(e -> Objects.equals(idOf(e), id));
        }
    }

    @Override
    public int getMaxId() {
        synchronized (cache) {
            return cache.stream()
                    .map(this::idOf)
                    .filter(Objects::nonNull)
                    .max(Integer::compareTo)
                    .orElse(0);
        }
    }

    @Override
    public void saveAll() {
        synchronized (cache) {
            if (!isConfigured()) {
                return;
            }
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                try (PreparedStatement del = conn.prepareStatement(deleteSql());
                     PreparedStatement ins = conn.prepareStatement(insertSql())) {
                    del.executeUpdate();
                    for (T entity : cache) {
                        bindInsert(ins, entity);
                        ins.addBatch();
                    }
                    ins.executeBatch();
                    conn.commit();
                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }
            } catch (SQLException e) {
                System.err.println("[" + cacheLabel() + "] saveAll failed (" + e.getMessage()
                        + "); in-memory state retained, will retry on next saveAll.");
            }
        }
    }

    /**
     * Computes the next primary key (max id + 1) under the cache monitor, so
     * concurrent callers never observe a duplicate id.
     *
     * @return the next available primary key
     */
    protected int nextId() {
        synchronized (cache) {
            return getMaxId() + 1;
        }
    }

    /* ---- Connection & schema ---- */

    private static boolean isConfigured() {
        return URL != null && !URL.trim().isEmpty();
    }

    private static Connection getConnection() throws SQLException {
        ensureSchema();
        return openConnection();
    }

    private static void ensureSchema() throws SQLException {
        if (schemaInitialized) {
            return;
        }
        synchronized (SCHEMA_LOCK) {
            if (schemaInitialized) {
                return;
            }
            try (Connection conn = openConnection();
                 Statement stmt = conn.createStatement()) {
                for (String sql : CREATE_TABLES) {
                    stmt.execute(sql);
                }
            }
            schemaInitialized = true;
        }
    }

    private static Connection openConnection() throws SQLException {
        if (USER == null) {
            return DriverManager.getConnection(URL);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static final String[] CREATE_TABLES = {
            "CREATE TABLE IF NOT EXISTS user ("
                    + "user_id INT PRIMARY KEY, "
                    + "username VARCHAR(64) NOT NULL, "
                    + "password VARCHAR(128) NOT NULL, "
                    + "role VARCHAR(16) NOT NULL, "
                    + "register_time DATETIME)",
            "CREATE TABLE IF NOT EXISTS campus_resource ("
                    + "id INT PRIMARY KEY, "
                    + "name VARCHAR(128) NOT NULL, "
                    + "type VARCHAR(32) NOT NULL, "
                    + "status VARCHAR(16) NOT NULL, "
                    + "location VARCHAR(255), "
                    + "description VARCHAR(512))",
            "CREATE TABLE IF NOT EXISTS reserve_record ("
                    + "record_id INT PRIMARY KEY, "
                    + "resource_id INT NOT NULL, "
                    + "applicant_user_id INT NOT NULL, "
                    + "apply_time DATETIME, "
                    + "reserve_start_time DATETIME, "
                    + "reserve_end_time DATETIME, "
                    + "status VARCHAR(16) NOT NULL, "
                    + "remark VARCHAR(512), "
                    + "reject_reason VARCHAR(512), "
                    + "audit_time DATETIME)"
    };
}