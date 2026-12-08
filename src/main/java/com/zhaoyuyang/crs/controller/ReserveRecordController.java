package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.common.BusinessException;
import com.zhaoyuyang.crs.common.LogAspect;
import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatDTO;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.StatusStatDTO;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserStatDTO;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.exception.InvalidStatusException;
import com.zhaoyuyang.crs.exception.InvalidTimeException;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PermissionDeniedException;
import com.zhaoyuyang.crs.exception.ResourceNotFoundException;
import com.zhaoyuyang.crs.exception.TimeConflictException;
import com.zhaoyuyang.crs.service.ResourceService;
import com.zhaoyuyang.crs.service.ReserveRecordService;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * MVC Controller for reservation record operations.
 * Orchestrates {@link ReserveRecordService} calls,
 * wraps outcomes into {@link Result},
 * and translates business exceptions into user-friendly messages.
 */
public final class ReserveRecordController {

    private static final ReserveRecordService reserveService = ReserveRecordService.getInstance();

    private ReserveRecordController() {
    }

    /**
     * Submits a new reservation (student-only). The resource must be currently AVAILABLE.
     *
     * @param student    the submitting student
     * @param resourceId the id of the resource to reserve
     * @param start      the desired reservation start time
     * @param end        the desired reservation end time
     * @param remark     a remark for the reservation
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> submit(User student, int resourceId,
                                      LocalDateTime start, LocalDateTime end, String remark) {
        try {
            ValidationUtil.requireNonNull(student, "Student");
            ValidationUtil.requirePositive(resourceId, "Resource id");
            ValidationUtil.requireNonNull(start, "Start time");
            ValidationUtil.requireNonNull(end, "End time");
            ValidationUtil.requireNonBlank(remark, "Remark");

            CampusResource resource = ResourceService.getInstance().findResourceById(resourceId);
            if (resource.getStatus() != ResourceStatus.AVAILABLE) {
                return Result.fail("Resource is not available for reservation (status: "
                        + resource.getStatus() + ")");
            }
        } catch (ResourceNotFoundException e) {
            return Result.fail("Resource not found: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        }

        try {
            LogAspect.invoke(reserveService, "submitReservation", student.getUsername(),
                    student, resourceId, start, end, remark);
            return Result.success("Reservation submitted successfully, awaiting admin review");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (InvalidTimeException e) {
            return Result.fail("Invalid time: " + e.getMessage());
        } catch (TimeConflictException e) {
            return Result.fail("Time conflict: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Submit failed: " + e.getMessage());
        }
    }

    /**
     * Returns all reservations owned by the given student, newest first.
     *
     * @param student the requesting student
     * @return a {@link Result} containing the sorted reservation list
     */
    public static Result<List<ReserveRecord>> getMy(User student) {
        try {
            ValidationUtil.requireNonNull(student, "Student");
            List<ReserveRecord> list = reserveService.getMyReservations(student);
            List<ReserveRecord> sorted = list.stream()
                    .sorted(Comparator.comparingInt(ReserveRecord::getRecordId).reversed())
                    .collect(Collectors.toList());
            return Result.success("Found " + sorted.size() + " reservation records", sorted);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * Cancels a reservation owned by the student.
     * If the reservation was PASS, the resource is released.
     *
     * @param student  the requesting student
     * @param recordId the id of the reservation to cancel
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> cancel(User student, int recordId) {
        try {
            ValidationUtil.requireNonNull(student, "Student");
            ValidationUtil.requirePositive(recordId, "Record id");
            LogAspect.invoke(reserveService, "cancelReservation", student.getUsername(), student, recordId);
            return Result.success("Reservation cancelled successfully");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (InvalidStatusException e) {
            return Result.fail("Cannot cancel: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Cancel failed: " + e.getMessage());
        }
    }

    /**
     * Returns every reservation in the system (admin-only).
     *
     * @param admin the requesting admin
     * @return a {@link Result} containing all reservations
     */
    public static Result<List<ReserveRecord>> getAll(User admin) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            List<ReserveRecord> list = reserveService.getAllReservations(admin);
            return Result.success("Found " + list.size() + " reservation records", list);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * Approves a PENDING reservation (admin-only).
     * Transitions it to PASS and occupies the resource.
     *
     * @param admin    the approving admin
     * @param recordId the id of the reservation to approve
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> approve(User admin, int recordId) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            ValidationUtil.requirePositive(recordId, "Record id");
            LogAspect.invoke(reserveService, "approveReservation", admin.getUsername(), admin, recordId);
            return Result.success("Reservation approved successfully");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (InvalidStatusException e) {
            return Result.fail("Cannot approve: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Approve failed: " + e.getMessage());
        }
    }

    /**
     * Rejects a PENDING reservation with a reason (admin-only).
     * Transitions it to REJECT.
     *
     * @param admin        the rejecting admin
     * @param recordId     the id of the reservation to reject
     * @param rejectReason the reason for rejection
     * @return a {@link Result} indicating success or failure
     */
    public static Result<Void> reject(User admin, int recordId, String rejectReason) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            ValidationUtil.requirePositive(recordId, "Record id");
            ValidationUtil.requireNonBlank(rejectReason, "Reject reason");
            LogAspect.invoke(reserveService, "rejectReservation", admin.getUsername(), admin, recordId, rejectReason);
            return Result.success("Reservation rejected (reason: " + rejectReason + ")");
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (InvalidStatusException e) {
            return Result.fail("Cannot reject: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Reject failed: " + e.getMessage());
        }
    }

    /**
     * Returns all PENDING reservations (admin-only).
     *
     * @param admin the requesting admin
     * @return a {@link Result} containing pending reservations
     */
    public static Result<List<ReserveRecord>> getPending(User admin) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            List<ReserveRecord> list = reserveService.getPendingReservations(admin);
            return Result.success("Found " + list.size() + " pending reservations", list);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * Searches reservations by optional filters. Any filter that is null or empty is ignored.
     * Results are sorted by record id descending (newest first).
     *
     * @param resourceId the resource id filter (nullable)
     * @param applicant  the applicant username filter (nullable or empty)
     * @param status     the reservation status filter (nullable)
     * @return a {@link Result} containing matching reservations
     */
    public static Result<List<ReserveRecord>> search(Integer resourceId, String applicant, ReserveStatus status) {
        List<ReserveRecord> list = reserveService.searchReservations(resourceId, applicant, status);
        List<ReserveRecord> sorted = list.stream()
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId).reversed())
                .collect(Collectors.toList());
        return Result.success("Found " + sorted.size() + " matching records", sorted);
    }

    /* ---- Statistics (admin-only) ---- */

    /**
     * Returns per-resource reservation statistics (admin-only).
     *
     * @param admin the requesting admin
     * @return a {@link Result} carrying the resource statistics list
     */
    public static Result<List<ResourceStatDTO>> resourceStatistics(User admin) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            List<ResourceStatDTO> stats = reserveService.getResourceStatistics(admin);
            return Result.success("Resource statistics generated (" + stats.size() + " resources)", stats);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Statistics failed: " + e.getMessage());
        }
    }

    /**
     * Returns the top-N hottest resources by approval count (admin-only).
     *
     * @param admin the requesting admin
     * @param topN  the number of top resources
     * @return a {@link Result} carrying at most {@code topN} resource stats
     */
    public static Result<List<ResourceStatDTO>> hotResources(User admin, int topN) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            if (topN <= 0) {
                return Result.fail("Top-N must be a positive number");
            }
            List<ResourceStatDTO> stats = reserveService.getHotResources(admin, topN);
            return Result.success("Top " + topN + " hot resources", stats);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Hot resources failed: " + e.getMessage());
        }
    }

    /**
     * Returns per-applicant reservation statistics (admin-only).
     *
     * @param admin the requesting admin
     * @return a {@link Result} carrying the user statistics list
     */
    public static Result<List<UserStatDTO>> userStatistics(User admin) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            List<UserStatDTO> stats = reserveService.getUserStatistics(admin);
            return Result.success("User statistics generated (" + stats.size() + " users)", stats);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Statistics failed: " + e.getMessage());
        }
    }

    /**
     * Returns a global overview of reservation status counts (admin-only).
     *
     * @param admin the requesting admin
     * @return a {@link Result} carrying the status overview list
     */
    public static Result<List<StatusStatDTO>> statusOverview(User admin) {
        try {
            ValidationUtil.requireNonNull(admin, "Admin");
            List<StatusStatDTO> overview = reserveService.getStatusOverview(admin);
            return Result.success("Status overview generated", overview);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Status overview failed: " + e.getMessage());
        }
    }
}