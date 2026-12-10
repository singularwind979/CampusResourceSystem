package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

/**
 * JDBC-backed implementation of {@link UserDao}. Caching/flushing behavior is
 * inherited from {@link AbstractDBDao}; this class supplies the user-specific
 * SQL, row mapping and insert binding.
 */
public class DBUserDao extends AbstractDBDao<User> implements UserDao {

    private static class Holder {
        private static final DBUserDao INSTANCE = new DBUserDao();
    }

    /**
     * Returns the singleton instance of {@code DBUserDao}.
     *
     * @return the singleton DBUserDao
     */
    public static DBUserDao getInstance() {
        return Holder.INSTANCE;
    }

    private DBUserDao() {
    }

    @Override
    protected Integer idOf(User entity) {
        return entity.getUserId();
    }

    @Override
    protected String cacheLabel() {
        return "DBUserDao";
    }

    @Override
    protected String loadSql() {
        return "SELECT user_id, username, password, role, register_time FROM user ORDER BY user_id";
    }

    @Override
    protected String deleteSql() {
        return "DELETE FROM user";
    }

    @Override
    protected String insertSql() {
        return "INSERT INTO user (user_id, username, password, role, register_time) "
                + "VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    public void addWithNextId(User entity) {
        synchronized (cache()) {
            entity.setUserId(nextId());
            add(entity);
        }
    }

    /* ---- Convenience queries ---- */

    @Override
    public Optional<User> findByUsername(String username) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(u -> u.getUsername().equals(username))
                    .findFirst();
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    /* ---- Row mapping ---- */

    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRole(parseUserRole(rs.getString("role")));
        Timestamp ts = rs.getTimestamp("register_time");
        u.setRegisterTime(ts == null ? null : ts.toLocalDateTime());
        return u;
    }

    @Override
    protected void bindInsert(PreparedStatement ps, User u) throws SQLException {
        ps.setInt(1, u.getUserId());
        ps.setString(2, u.getUsername());
        ps.setString(3, u.getPassword());
        ps.setString(4, u.getRole() == null ? null : u.getRole().name());
        ps.setTimestamp(5, u.getRegisterTime() == null
                ? null : Timestamp.valueOf(u.getRegisterTime()));
    }

    private static UserRole parseUserRole(String value) {
        if (value == null) {
            return null;
        }
        try {
            return UserRole.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}