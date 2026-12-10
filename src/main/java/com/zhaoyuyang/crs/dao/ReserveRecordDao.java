package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.serializer.ReserveRecordSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Data access layer for ReserveRecord entities, implemented as a static-inner-class singleton.
 * Implements {@link Dao} for PK-based CRUD, plus applicant/status-based convenience queries.
 * No business validation or custom exception throwing.
 */
public class ReserveRecordDao implements Dao<ReserveRecord> {

    private static class Holder {
        private static final ReserveRecordDao INSTANCE = new ReserveRecordDao();
    }

    /**
     * Returns the singleton instance of {@code ReserveRecordDao}.
     *
     * @return the singleton ReserveRecordDao
     */
    public static ReserveRecordDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/reserve.txt");

    private final List<ReserveRecord> reserveRecords;

    private ReserveRecordDao() {
        this.reserveRecords = FileUtil.loadAllData(PATH, ReserveRecordSerializer.getInstance());
    }

    /* ---- PK-CRUD (Dao<ReserveRecord>) ---- */

    /**
     * Returns all reservation records currently in the system.
     *
     * @return a snapshot copy of all reservation records
     */
    @Override
    public List<ReserveRecord> findAll() {
        synchronized (reserveRecords) {
            return new ArrayList<>(reserveRecords);
        }
    }

    /**
     * Finds a reservation record by its unique record id.
     *
     * @param id the primary key of the record to find
     * @return an {@link Optional} containing the matching record, or empty if not found
     */
    @Override
    public Optional<ReserveRecord> findById(int id) {
        synchronized (reserveRecords) {
            return reserveRecords.stream()
                    .filter(r -> r.getRecordId() == id)
                    .findFirst();
        }
    }

    /**
     * Checks whether a reservation record with the given id exists.
     *
     * @param id the primary key to check
     * @return {@code true} if a record with that id exists
     */
    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    /**
     * Adds a new reservation record to the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param entity the record to add
     */
    @Override
    public void add(ReserveRecord entity) {
        synchronized (reserveRecords) {
            reserveRecords.add(entity);
        }
    }

    /**
     * Removes the reservation record with the given id from the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param id the primary key of the record to remove
     */
    @Override
    public void removeById(int id) {
        synchronized (reserveRecords) {
            reserveRecords.removeIf(r -> r.getRecordId() == id);
        }
    }

    /**
     * Persists the current in-memory reservation list to the data file.
     */
    @Override
    public void saveAll() {
        synchronized (reserveRecords) {
            FileUtil.saveAllData(PATH, reserveRecords, ReserveRecordSerializer.getInstance());
        }
    }

    /**
     * Returns the maximum reservation record id currently in use.
     *
     * @return the maximum record id, or 0 if no records exist
     */
    @Override
    public int getMaxId() {
        synchronized (reserveRecords) {
            return reserveRecords.stream()
                    .mapToInt(ReserveRecord::getRecordId)
                    .max()
                    .orElse(0);
        }
    }

    /**
     * Assigns the next record id and adds the record in one atomic step, so concurrent
     * submissions never produce duplicate record ids.
     *
     * @param entity the record to add; its recordId is overwritten with the generated id
     */
    public void addWithNextId(ReserveRecord entity) {
        synchronized (reserveRecords) {
            entity.setRecordId(getMaxId() + 1);
            reserveRecords.add(entity);
        }
    }

    /* ---- Convenience queries ---- */

    /**
     * Returns all reservations submitted by the given applicant, sorted by record id ascending.
     *
     * @param userId the applicant user id
     * @return a sorted list of reservations owned by that applicant
     */
    public List<ReserveRecord> findByApplicantId(int userId) {
        synchronized (reserveRecords) {
            return reserveRecords.stream()
                    .filter(r -> r.getApplicantUserId() == userId)
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                    .collect(Collectors.toList());
        }
    }

    /**
     * Checks whether a resource has any reservation with status {@link ReserveStatus#PASS}.
     *
     * @param resourceId the resource id to check
     * @return {@code true} if a PASS reservation exists for that resource
     */
    public boolean hasPassReservation(int resourceId) {
        synchronized (reserveRecords) {
            return reserveRecords.stream()
                    .anyMatch(r -> r.getResourceId() == resourceId
                            && r.getStatus() == ReserveStatus.PASS);
        }
    }

    /**
     * Returns all reservations with the given status, sorted by record id ascending.
     *
     * @param target the reservation status to filter by
     * @return a sorted list of matching reservations
     */
    public List<ReserveRecord> findByStatus(ReserveStatus target) {
        synchronized (reserveRecords) {
            return reserveRecords.stream()
                    .filter(r -> r.getStatus() == target)
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                    .collect(Collectors.toList());
        }
    }

    /**
     * Searches reservations by a combination of optional filters.
     * Any filter that is {@code null} or empty is ignored.
     * Results are sorted by record id ascending.
     *
     * @param resourceId the resource id filter (nullable)
     * @param applicantId the applicant user id filter (nullable)
     * @param status      the reservation status filter (nullable)
     * @return a sorted list of matching reservations
     */
    public List<ReserveRecord> search(Integer resourceId, Integer applicantId, ReserveStatus status) {
        synchronized (reserveRecords) {
            return reserveRecords.stream()
                    .filter(r -> resourceId == null || r.getResourceId() == resourceId)
                    .filter(r -> applicantId == null || r.getApplicantUserId() == applicantId)
                    .filter(r -> status == null || r.getStatus() == status)
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                    .collect(Collectors.toList());
        }
    }
}