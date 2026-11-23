package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.serializer.ReserveRecordSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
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
     * @return an unmodifiable list of all reservation records
     */
    @Override
    public List<ReserveRecord> findAll() {
        return reserveRecords;
    }

    /**
     * Finds a reservation record by its unique record id.
     *
     * @param id the primary key of the record to find
     * @return an {@link Optional} containing the matching record, or empty if not found
     */
    @Override
    public Optional<ReserveRecord> findById(int id) {
        return reserveRecords.stream()
                .filter(r -> r.getRecordId() == id)
                .findFirst();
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
        reserveRecords.add(entity);
    }

    /**
     * Removes the reservation record with the given id from the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param id the primary key of the record to remove
     */
    @Override
    public void removeById(int id) {
        reserveRecords.removeIf(r -> r.getRecordId() == id);
    }

    /**
     * Persists the current in-memory reservation list to the data file.
     */
    @Override
    public void saveAll() {
        FileUtil.saveAllData(PATH, reserveRecords, ReserveRecordSerializer.getInstance());
    }

    /**
     * Returns the maximum reservation record id currently in use.
     *
     * @return the maximum record id, or 0 if no records exist
     */
    @Override
    public int getMaxId() {
        return reserveRecords.stream()
                .mapToInt(ReserveRecord::getRecordId)
                .max()
                .orElse(0);
    }

    /* ---- Convenience queries ---- */

    /**
     * Returns all reservations submitted by the given applicant, sorted by record id ascending.
     *
     * @param username the applicant username
     * @return a sorted list of reservations owned by that applicant
     */
    public List<ReserveRecord> findByApplicant(String username) {
        return reserveRecords.stream()
                .filter(r -> r.getApplicantUsername().equals(username))
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList());
    }

    /**
     * Checks whether a resource has any reservation with status {@link ReserveStatus#PASS}.
     *
     * @param resourceId the resource id to check
     * @return {@code true} if a PASS reservation exists for that resource
     */
    public boolean hasPassReservation(int resourceId) {
        return reserveRecords.stream()
                .anyMatch(r -> r.getResourceId() == resourceId
                        && r.getStatus() == ReserveStatus.PASS);
    }

    /**
     * Returns all reservations with the given status, sorted by record id ascending.
     *
     * @param target the reservation status to filter by
     * @return a sorted list of matching reservations
     */
    public List<ReserveRecord> findByStatus(ReserveStatus target) {
        return reserveRecords.stream()
                .filter(r -> r.getStatus() == target)
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList());
    }

    /**
     * Searches reservations by a combination of optional filters.
     * Any filter that is {@code null} or empty is ignored.
     * Results are sorted by record id ascending.
     *
     * @param resourceId the resource id filter (nullable)
     * @param applicant  the applicant username filter (nullable or empty)
     * @param status     the reservation status filter (nullable)
     * @return a sorted list of matching reservations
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