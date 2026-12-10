package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.serializer.ReserveRecordSerializer;
import com.zhaoyuyang.crs.serializer.Serializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * File-backed implementation of {@link ReserveRecordDao}, storing reservation
 * records as serialized lines in {@code data/reserve.txt}. Implemented as a
 * static-inner-class singleton. No business validation or custom exception throwing.
 */
public class FileReserveRecordDao extends AbstractFileDao<ReserveRecord> implements ReserveRecordDao {

    private static class Holder {
        private static final FileReserveRecordDao INSTANCE = new FileReserveRecordDao();
    }

    /**
     * Returns the singleton instance of {@code FileReserveRecordDao}.
     *
     * @return the singleton FileReserveRecordDao
     */
    public static FileReserveRecordDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/reserve.txt");

    private FileReserveRecordDao() {
    }

    @Override
    protected Path path() {
        return PATH;
    }

    @Override
    protected Serializer<ReserveRecord> serializer() {
        return ReserveRecordSerializer.getInstance();
    }

    @Override
    protected Integer idOf(ReserveRecord entity) {
        return entity.getRecordId();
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
}