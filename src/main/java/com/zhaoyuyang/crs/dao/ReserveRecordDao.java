package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;

import java.util.List;

/**
 * Data access contract for {@link ReserveRecord} entities.
 * Extends the generic {@link Dao} with applicant/status-based convenience queries.
 * Implementations are produced by {@link DaoFactory} according to the configured
 * storage type, so service layers depend only on this abstraction.
 */
public interface ReserveRecordDao extends Dao<ReserveRecord> {

    /**
     * Assigns the next record id and adds the record in one atomic step, so concurrent
     * submissions never produce duplicate record ids.
     *
     * @param entity the record to add; its recordId is overwritten with the generated id
     */
    void addWithNextId(ReserveRecord entity);

    /**
     * Returns all reservations submitted by the given applicant, sorted by record id ascending.
     *
     * @param userId the applicant user id
     * @return a sorted list of reservations owned by that applicant
     */
    List<ReserveRecord> findByApplicantId(int userId);

    /**
     * Checks whether a resource has any reservation with status {@link ReserveStatus#PASS}.
     *
     * @param resourceId the resource id to check
     * @return {@code true} if a PASS reservation exists for that resource
     */
    boolean hasPassReservation(int resourceId);

    /**
     * Returns all reservations with the given status, sorted by record id ascending.
     *
     * @param target the reservation status to filter by
     * @return a sorted list of matching reservations
     */
    List<ReserveRecord> findByStatus(ReserveStatus target);

    /**
     * Searches reservations by a combination of optional filters.
     * Any filter that is {@code null} or empty is ignored.
     * Results are sorted by record id ascending.
     *
     * @param resourceId  the resource id filter (nullable)
     * @param applicantId the applicant user id filter (nullable)
     * @param status      the reservation status filter (nullable)
     * @return a sorted list of matching reservations
     */
    List<ReserveRecord> search(Integer resourceId, Integer applicantId, ReserveStatus status);
}