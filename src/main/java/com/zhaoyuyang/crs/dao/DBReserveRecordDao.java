package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JDBC-backed implementation of {@link ReserveRecordDao}. Caching/flushing
 * behavior is inherited from {@link AbstractDBDao}; this class supplies the
 * reservation-specific SQL, row mapping and insert binding.
 */
public class DBReserveRecordDao extends AbstractDBDao<ReserveRecord> implements ReserveRecordDao {

    private static class Holder {
        private static final DBReserveRecordDao INSTANCE = new DBReserveRecordDao();
    }

    /**
     * Returns the singleton instance of {@code DBReserveRecordDao}.
     *
     * @return the singleton DBReserveRecordDao
     */
    public static DBReserveRecordDao getInstance() {
        return Holder.INSTANCE;
    }

    private DBReserveRecordDao() {
    }

    @Override
    protected Integer idOf(ReserveRecord entity) {
        return entity.getRecordId();
    }

    @Override
    protected String cacheLabel() {
        return "DBReserveRecordDao";
    }

    @Override
    protected String loadSql() {
        return "SELECT record_id, resource_id, applicant_user_id, apply_time, "
                + "reserve_start_time, reserve_end_time, status, remark, reject_reason, audit_time "
                + "FROM reserve_record ORDER BY record_id";
    }

    @Override
    protected String deleteSql() {
        return "DELETE FROM reserve_record";
    }

    @Override
    protected String insertSql() {
        return "INSERT INTO reserve_record (record_id, resource_id, applicant_user_id, "
                + "apply_time, reserve_start_time, reserve_end_time, status, remark, "
                + "reject_reason, audit_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    @Override
    public void addWithNextId(ReserveRecord entity) {
        synchronized (cache()) {
            entity.setRecordId(nextId());
            add(entity);
        }
    }

    /* ---- Convenience queries ---- */

    @Override
    public List<ReserveRecord> findByApplicantId(int userId) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(r -> r.getApplicantUserId() == userId)
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                    .collect(Collectors.toList());
        }
    }

    @Override
    public boolean hasPassReservation(int resourceId) {
        synchronized (cache()) {
            return cache().stream()
                    .anyMatch(r -> r.getResourceId() == resourceId
                            && r.getStatus() == ReserveStatus.PASS);
        }
    }

    @Override
    public List<ReserveRecord> findByStatus(ReserveStatus target) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(r -> r.getStatus() == target)
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                    .collect(Collectors.toList());
        }
    }

    @Override
    public List<ReserveRecord> search(Integer resourceId, Integer applicantId, ReserveStatus status) {
        synchronized (cache()) {
            return cache().stream()
                    .filter(r -> resourceId == null || r.getResourceId() == resourceId)
                    .filter(r -> applicantId == null || r.getApplicantUserId() == applicantId)
                    .filter(r -> status == null || r.getStatus() == status)
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                    .collect(Collectors.toList());
        }
    }

    /* ---- Row mapping ---- */

    @Override
    protected ReserveRecord mapRow(ResultSet rs) throws SQLException {
        ReserveRecord r = new ReserveRecord();
        r.setRecordId(rs.getInt("record_id"));
        r.setResourceId(rs.getInt("resource_id"));
        r.setApplicantUserId(rs.getInt("applicant_user_id"));
        Timestamp apply = rs.getTimestamp("apply_time");
        r.setApplyTime(apply == null ? null : apply.toLocalDateTime());
        Timestamp start = rs.getTimestamp("reserve_start_time");
        r.setReserveStartTime(start == null ? null : start.toLocalDateTime());
        Timestamp end = rs.getTimestamp("reserve_end_time");
        r.setReserveEndTime(end == null ? null : end.toLocalDateTime());
        r.setStatus(parseStatus(rs.getString("status")));
        r.setRemark(rs.getString("remark"));
        r.setRejectReason(rs.getString("reject_reason"));
        Timestamp audit = rs.getTimestamp("audit_time");
        r.setAuditTime(audit == null ? null : audit.toLocalDateTime());
        return r;
    }

    @Override
    protected void bindInsert(PreparedStatement ps, ReserveRecord r) throws SQLException {
        ps.setInt(1, r.getRecordId());
        ps.setInt(2, r.getResourceId());
        ps.setInt(3, r.getApplicantUserId());
        ps.setTimestamp(4, r.getApplyTime() == null
                ? null : Timestamp.valueOf(r.getApplyTime()));
        ps.setTimestamp(5, r.getReserveStartTime() == null
                ? null : Timestamp.valueOf(r.getReserveStartTime()));
        ps.setTimestamp(6, r.getReserveEndTime() == null
                ? null : Timestamp.valueOf(r.getReserveEndTime()));
        ps.setString(7, r.getStatus() == null ? null : r.getStatus().name());
        ps.setString(8, r.getRemark());
        ps.setString(9, r.getRejectReason());
        ps.setTimestamp(10, r.getAuditTime() == null
                ? null : Timestamp.valueOf(r.getAuditTime()));
    }

    private static ReserveStatus parseStatus(String value) {
        if (value == null) {
            return null;
        }
        try {
            return ReserveStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}