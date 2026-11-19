package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.ReserveDao;
import com.zhaoyuyang.crs.entity.*;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Business service layer for reservation operations.
 * Coordinates student submission, admin review and resource state linkage,
 * delegating persistence to the reservation DAO and returning unified {@link Result} outcomes.
 * Implemented as an enum singleton to guarantee global uniqueness.
 */
public enum ReserveService {

    /** The singleton instance of the ReserveService. */
    INSTANCE;

    private final ReserveDao reserveDao = DaoFactory.getReserveRecordDao();

    /* ---- ID generation ---- */

    private int getMaxRecordId() {
        return reserveDao.getMaxId();
    }

    /* ---- Helpers ---- */

    private void requireTimeValid(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new InvalidTimeException("Start time cannot be after end time");
        }
        if (endTime.isBefore(LocalDateTime.now())) {
            throw new InvalidTimeException("End time cannot be before current time");
        }
    }

    private void requireNoTimeConflict(int resourceId, LocalDateTime startTime,
                                              LocalDateTime endTime) {
        boolean conflict = reserveDao.findAll().stream()
                .filter(r -> r.getResourceId() == resourceId)
                .filter(r -> r.getStatus() == ReserveStatus.PASS)
                .anyMatch(r -> r.getReserveStartTime().isBefore(endTime)
                        && r.getReserveEndTime().isAfter(startTime));
        if (conflict) {
            throw new TimeConflictException(
                    "Time conflict: the resource is already reserved by another PASS reservation");
        }
    }

    private void requireReservationExists(int recordId) {
        if (!reserveDao.existsById(recordId)) {
            throw new ResourceNotFoundException("Reservation record " + recordId + " not found");
        }
    }

    private void requireReservationOwnership(ReserveRecord record, String username) {
        if (!Objects.equals(record.getApplicantUsername(), username)) {
            throw new PermissionDeniedException("You can only operate on your own reservations");
        }
    }

    /**
     * Unified state-transition gate for the reservation state machine.
     * Delegates legality checks to {@link ReserveStatus#canTransitionTo};
     * throws {@link InvalidStatusException} and leaves the record untouched on failure.
     * This is the single point through which reservation status mutations flow.
     *
     * @param record the record to mutate
     * @param target the target status
     */
    private void transitionStatus(ReserveRecord record, ReserveStatus target) {
        if (!record.getStatus().canTransitionTo(target)) {
            throw new InvalidStatusException("Illegal status transition for reservation "
                    + record.getRecordId() + ": " + record.getStatus() + " -> " + target);
        }
        record.setStatus(target);
    }

    /* ---- Student operations ---- */

    public Result<Void> submitReservation(User student, int resourceId,
                                                 LocalDateTime startTime, LocalDateTime endTime, String remark) {
        UserService.requireStudent(student);
        ValidationUtil.requireNonNull(student, "Student");
        ValidationUtil.requireNonBlank(remark, "Remark");

        Result<CampusResource> resourceResult = ResourceService.INSTANCE.findResourceById(resourceId);
        if (resourceResult.isFail()) {
            return Result.fail(resourceResult.getMessage());
        }
        CampusResource resource = resourceResult.getData();
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResourceOccupiedException("Resource " + resourceId
                    + " is not available for reservation (current: " + resource.getStatus() + ")");
        }
        requireTimeValid(startTime, endTime);
        requireNoTimeConflict(resourceId, startTime, endTime);

        ReserveRecord record = new ReserveRecord();
        record.setRecordId(getMaxRecordId() + 1);
        record.setResourceId(resourceId);
        record.setApplicantUsername(student.getUsername());
        record.setApplyTime(LocalDateTime.now());
        record.setReserveStartTime(startTime);
        record.setReserveEndTime(endTime);
        record.setStatus(ReserveStatus.PENDING);
        record.setRemark(remark);
        reserveDao.add(record);
        reserveDao.saveAll();
        return Result.success("Reservation submitted successfully, pending admin review");
    }

    public Result<List<ReserveRecord>> getMyReservations(User student) {
        UserService.requireStudent(student);
        return Result.success(reserveDao.findByApplicant(student.getUsername()));
    }

    public Result<Void> cancelReservation(User student, int recordId) {
        UserService.requireStudent(student);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId).getData();
        requireReservationOwnership(record, student.getUsername());

        ReserveStatus previousStatus = record.getStatus();
        transitionStatus(record, ReserveStatus.CANCEL);

        if (previousStatus == ReserveStatus.PASS) {
            ResourceService.INSTANCE.release(record.getResourceId());
        }
        reserveDao.saveAll();
        return Result.success("Reservation cancelled successfully");
    }

    /* ---- Admin operations ---- */

    public Result<List<ReserveRecord>> getAllReservations(User admin) {
        UserService.requireAdmin(admin);
        return Result.success(reserveDao.findAll().stream()
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList()));
    }

    public Result<Void> approveReservation(User admin, int recordId) {
        UserService.requireAdmin(admin);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId).getData();

        transitionStatus(record, ReserveStatus.PASS);
        record.setAuditTime(LocalDateTime.now());
        ResourceService.INSTANCE.occupy(record.getResourceId());

        reserveDao.saveAll();
        return Result.success("Reservation approved successfully");
    }

    public Result<Void> rejectReservation(User admin, int recordId, String rejectReason) {
        UserService.requireAdmin(admin);
        ValidationUtil.requireNonBlank(rejectReason, "Reject reason");
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId).getData();

        transitionStatus(record, ReserveStatus.REJECT);
        record.setRejectReason(rejectReason);
        record.setAuditTime(LocalDateTime.now());

        reserveDao.saveAll();
        return Result.success("Reservation rejected successfully (reason: " + rejectReason + ")");
    }

    public Result<List<ReserveRecord>> getPendingReservations(User admin) {
        UserService.requireAdmin(admin);
        return Result.success(reserveDao.findByStatus(ReserveStatus.PENDING));
    }

    public Result<List<ReserveRecord>> searchReservations(Integer resourceId,
                                                                 String applicant, ReserveStatus status) {
        return Result.success(reserveDao.search(resourceId, applicant, status));
    }

    /* ---- Internal ---- */

    private Result<ReserveRecord> findReservationById(int recordId) {
        return reserveDao.findById(recordId)
                .map(Result::success)
                .orElseGet(() -> Result.fail("Reservation record " + recordId + " not found"));
    }
}