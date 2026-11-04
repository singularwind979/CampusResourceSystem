package com.zhaoyuyang.crs.manager;

import com.zhaoyuyang.crs.entity.*;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.util.ReserveRecordSerializer;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ReserveManager {

    private ReserveManager() {
    }

    private static final Path RESERVE_PATH = Paths.get("data/reserve.txt");

    private static final List<ReserveRecord> reserveRecords =
            FileUtil.loadAllData(RESERVE_PATH, ReserveRecordSerializer.INSTANCE);

    /* ---- ID generation ---- */

    private static int getMaxRecordId() {
        return reserveRecords.stream()
                .mapToInt(ReserveRecord::getRecordId)
                .max()
                .orElse(0);
    }

    /* ---- Helpers ---- */

    private static void requireTimeValid(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime.isAfter(endTime)) {
            throw new InvalidTimeException("Start time cannot be after end time");
        }
        if (endTime.isBefore(LocalDateTime.now())) {
            throw new InvalidTimeException("End time cannot be before current time");
        }
    }

    private static void requireNoTimeConflict(int resourceId, LocalDateTime startTime,
                                              LocalDateTime endTime, int excludeRecordId) {
        boolean conflict = reserveRecords.stream()
                .filter(r -> r.getResourceId() == resourceId)
                .filter(r -> r.getStatus() == ReserveStatus.PASS)
                .filter(r -> excludeRecordId == 0 || r.getRecordId() != excludeRecordId)
                .anyMatch(r -> r.getReserveStartTime().isBefore(endTime)
                        && r.getReserveEndTime().isAfter(startTime));
        if (conflict) {
            throw new TimeConflictException(
                    "Time conflict: the resource is already reserved by another PASS reservation");
        }
    }

    private static void requireReservationExists(int recordId) {
        if (findReservationById(recordId).isFail()) {
            throw new ResourceNotFoundException("Reservation record " + recordId + " not found");
        }
    }

    private static void requireReservationOwnership(ReserveRecord record, String username) {
        if (!Objects.equals(record.getApplicantUsername(), username)) {
            throw new PermissionDeniedException("You can only operate on your own reservations");
        }
    }

    private static void requirePendingOrPass(ReserveRecord record) {
        if (record.getStatus() != ReserveStatus.PENDING && record.getStatus() != ReserveStatus.PASS) {
            throw new InvalidStatusException("Only PENDING or PASS reservations can be cancelled");
        }
    }

    private static void requirePending(ReserveRecord record) {
        if (record.getStatus() != ReserveStatus.PENDING) {
            throw new InvalidStatusException("Only PENDING reservations can be reviewed");
        }
    }

    /* ---- Student operations ---- */

    public static Result<Void> submitReservation(User student, int resourceId,
                                                 LocalDateTime startTime, LocalDateTime endTime, String remark) {
        UserManager.requireStudent(student);
        ValidationUtil.requireNonNull(student, "Student");
        ValidationUtil.requireNonBlank(remark, "Remark");

        Result<CampusResource> resourceResult = ResourceManager.findResourceById(resourceId);
        if (resourceResult.isFail()) {
            return Result.fail(resourceResult.getMessage());
        }
        CampusResource resource = resourceResult.getData();
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            return Result.fail("Resource is not available for reservation");
        }
        requireTimeValid(startTime, endTime);
        requireNoTimeConflict(resourceId, startTime, endTime, 0);

        ReserveRecord record = new ReserveRecord();
        record.setRecordId(getMaxRecordId() + 1);
        record.setResourceId(resourceId);
        record.setApplicantUsername(student.getUsername());
        record.setApplyTime(LocalDateTime.now());
        record.setReserveStartTime(startTime);
        record.setReserveEndTime(endTime);
        record.setStatus(ReserveStatus.PENDING);
        record.setRemark(remark);
        reserveRecords.add(record);
        persistReserve();
        return Result.success("Reservation submitted successfully, pending admin review");
    }

    public static Result<List<ReserveRecord>> getMyReservations(User student) {
        UserManager.requireStudent(student);
        return Result.success(reserveRecords.stream()
                .filter(r -> r.getApplicantUsername().equals(student.getUsername()))
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList()));
    }

    public static Result<Void> cancelReservation(User student, int recordId) {
        UserManager.requireStudent(student);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId).getData();
        requireReservationOwnership(record, student.getUsername());
        requirePendingOrPass(record);

        if (record.getStatus() == ReserveStatus.PASS) {
            Result<CampusResource> resourceResult = ResourceManager.findResourceById(record.getResourceId());
            if (resourceResult.isSuccess()) {
                resourceResult.getData().setStatus(ResourceStatus.AVAILABLE);
                ResourceManager.persistResource();
            }
        }
        record.setStatus(ReserveStatus.CANCEL);
        persistReserve();
        return Result.success("Reservation cancelled successfully");
    }

    /* ---- Admin operations ---- */

    public static Result<List<ReserveRecord>> getAllReservations(User admin) {
        UserManager.requireAdmin(admin);
        return Result.success(reserveRecords.stream()
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList()));
    }

    public static Result<Void> approveReservation(User admin, int recordId) {
        UserManager.requireAdmin(admin);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId).getData();
        requirePending(record);

        record.setStatus(ReserveStatus.PASS);
        Result<CampusResource> resourceResult = ResourceManager.findResourceById(record.getResourceId());
        if (resourceResult.isSuccess()) {
            resourceResult.getData().setStatus(ResourceStatus.OCCUPIED);
            ResourceManager.persistResource();
        }
        persistReserve();
        return Result.success("Reservation approved successfully");
    }

    public static Result<Void> rejectReservation(User admin, int recordId) {
        UserManager.requireAdmin(admin);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId).getData();
        requirePending(record);

        record.setStatus(ReserveStatus.REJECT);
        persistReserve();
        return Result.success("Reservation rejected successfully");
    }

    public static Result<List<ReserveRecord>> searchReservations(Integer resourceId,
                                                                 String applicant, ReserveStatus status) {
        return Result.success(reserveRecords.stream()
                .filter(r -> resourceId == null || r.getResourceId() == resourceId)
                .filter(r -> applicant == null || applicant.isEmpty()
                        || r.getApplicantUsername().equals(applicant))
                .filter(r -> status == null || r.getStatus() == status)
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList()));
    }

    public static boolean hasPassReservation(int resourceId) {
        return reserveRecords.stream()
                .anyMatch(r -> r.getResourceId() == resourceId
                        && r.getStatus() == ReserveStatus.PASS);
    }

    /* ---- Internal ---- */

    private static Result<ReserveRecord> findReservationById(int recordId) {
        return reserveRecords.stream()
                .filter(r -> r.getRecordId() == recordId)
                .findFirst()
                .map(Result::success)
                .orElseGet(() -> Result.fail("Reservation record " + recordId + " not found"));
    }

    private static void persistReserve() {
        FileUtil.saveAllData(RESERVE_PATH, reserveRecords, ReserveRecordSerializer.INSTANCE);
    }
}