package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.ReserveStatus;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.util.ReserveRecordSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Data access layer for ReserveRecord entities, implemented as an enum singleton.
 * Implements {@link Dao} for PK-based CRUD, plus applicant/status-based convenience queries.
 * No business validation or custom exception throwing.
 */
public enum ReserveDao implements Dao<ReserveRecord> {
    /** The singleton instance of the ReserveDao. */
    INSTANCE;

    private static final Path PATH = Paths.get("data/reserve.txt");

    private static final List<ReserveRecord> reserveRecords =
            FileUtil.loadAllData(PATH, ReserveRecordSerializer.INSTANCE);

    /* ---- PK-CRUD (Dao<ReserveRecord>) ---- */

    @Override
    public List<ReserveRecord> findAll() {
        return reserveRecords;
    }

    @Override
    public Optional<ReserveRecord> findById(int id) {
        return reserveRecords.stream()
                .filter(r -> r.getRecordId() == id)
                .findFirst();
    }

    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    @Override
    public void add(ReserveRecord entity) {
        reserveRecords.add(entity);
    }

    @Override
    public void removeById(int id) {
        reserveRecords.removeIf(r -> r.getRecordId() == id);
    }

    @Override
    public void saveAll() {
        FileUtil.saveAllData(PATH, reserveRecords, ReserveRecordSerializer.INSTANCE);
    }

    @Override
    public int getMaxId() {
        return reserveRecords.stream()
                .mapToInt(ReserveRecord::getRecordId)
                .max()
                .orElse(0);
    }

    /* ---- Convenience queries ---- */

    public List<ReserveRecord> findByApplicant(String username) {
        return reserveRecords.stream()
                .filter(r -> r.getApplicantUsername().equals(username))
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList());
    }

    public boolean hasPassReservation(int resourceId) {
        return reserveRecords.stream()
                .anyMatch(r -> r.getResourceId() == resourceId
                        && r.getStatus() == ReserveStatus.PASS);
    }

    /**
     * Filters reservation records by status, sorted by recordId ascending.
     *
     * @param target the status to filter by (e.g. {@link ReserveStatus#PENDING})
     * @return a new list containing only records matching the target status
     */
    public List<ReserveRecord> findByStatus(ReserveStatus target) {
        return reserveRecords.stream()
                .filter(r -> r.getStatus() == target)
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList());
    }

    /**
     * Multi-condition search on reservations.
     * null parameters act as "skip this filter".
     * Results are sorted by recordId ascending.
     */
    public List<ReserveRecord> search(Integer resourceId, String applicant, ReserveStatus status) {
        return reserveRecords.stream()
                .filter(r -> resourceId == null || r.getResourceId() == resourceId)
                .filter(r -> applicant == null || applicant.isEmpty()
                        || r.getApplicantUsername().equals(applicant))
                .filter(r -> status == null || r.getStatus() == status)
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList());
    }
}