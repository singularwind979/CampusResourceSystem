package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * JDBC-backed implementation of {@link ResourceDao}. Caching/flushing behavior
 * is inherited from {@link AbstractDBDao}; this class supplies the
 * resource-specific SQL, row mapping and insert binding.
 */
public class DBResourceDao extends AbstractDBDao<CampusResource> implements ResourceDao {

    private static class Holder {
        private static final DBResourceDao INSTANCE = new DBResourceDao();
    }

    /**
     * Returns the singleton instance of {@code DBResourceDao}.
     *
     * @return the singleton DBResourceDao
     */
    public static DBResourceDao getInstance() {
        return Holder.INSTANCE;
    }

    private DBResourceDao() {
    }

    @Override
    protected Integer idOf(CampusResource entity) {
        return entity.getId();
    }

    @Override
    protected String cacheLabel() {
        return "DBResourceDao";
    }

    @Override
    protected String loadSql() {
        return "SELECT id, name, type, status, location, description FROM campus_resource ORDER BY id";
    }

    @Override
    protected String deleteSql() {
        return "DELETE FROM campus_resource";
    }

    @Override
    protected String insertSql() {
        return "INSERT INTO campus_resource (id, name, type, status, location, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
    }

    /* ---- Convenience queries ---- */

    @Override
    public List<CampusResource> findByStatus(ResourceStatus status) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(r -> Objects.equals(r.getStatus(), status))
                    .sorted(Comparator.comparing(CampusResource::getId))
                    .collect(Collectors.toList());
        }
    }

    /* ---- Row mapping ---- */

    @Override
    protected CampusResource mapRow(ResultSet rs) throws SQLException {
        CampusResource r = new CampusResource();
        r.setId(rs.getInt("id"));
        r.setName(rs.getString("name"));
        r.setType(parseType(rs.getString("type")));
        r.setStatus(parseStatus(rs.getString("status")));
        r.setLocation(rs.getString("location"));
        r.setDescription(rs.getString("description"));
        return r;
    }

    @Override
    protected void bindInsert(PreparedStatement ps, CampusResource r) throws SQLException {
        ps.setInt(1, r.getId());
        ps.setString(2, r.getName());
        ps.setString(3, r.getType() == null ? null : r.getType().name());
        ps.setString(4, r.getStatus() == null ? null : r.getStatus().name());
        ps.setString(5, r.getLocation());
        ps.setString(6, r.getDescription());
    }

    private static ResourceType parseType(String value) {
        if (value == null) {
            return null;
        }
        try {
            return ResourceType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static ResourceStatus parseStatus(String value) {
        if (value == null) {
            return null;
        }
        try {
            return ResourceStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}