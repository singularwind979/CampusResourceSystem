package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.common.OperationLog;
import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.ReserveRecordDao;
import com.zhaoyuyang.crs.dao.ResourceDao;
import com.zhaoyuyang.crs.dao.UserDao;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ResourceStatDTO;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.StatusStatDTO;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.entity.UserStatDTO;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.exception.*;
import com.zhaoyuyang.crs.util.ThreadPoolUtil;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Business service layer for reservation record operations.
 * Handles student submissions, admin approval/rejection, status machine enforcement,
 * and cross-service resource state coordination,
 * delegates persistence to {@link ReserveRecordDao}.
 *
 */
public class ReserveRecordService {

    private static class Holder {
        private static final ReserveRecordService INSTANCE = new ReserveRecordService();
    }

    /**
     * Returns the singleton instance of {@code ReserveRecordService}.
     *
     * @return the singleton ReserveRecordService
     */
    public static ReserveRecordService getInstance() {
        return Holder.INSTANCE;
    }

    private ReserveRecordService() {
    }

    private final ReserveRecordDao reserveDao = DaoFactory.getReserveRecordDao();
    private final ResourceDao resourceDao = DaoFactory.getResourceDao();
    private final UserDao userDao = DaoFactory.getUserDao();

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

    private void requireReservationOwnership(ReserveRecord record, int userId) {
        if (record.getApplicantUserId() != userId) {
            throw new PermissionDeniedException("You can only operate on your own reservations");
        }
    }

    /**
     * Resolves an applicant username to its user id via Stream + Optional.
     *
     * @param username the applicant username
     * @return the matching user id, or {@code null} when the username is blank or unknown
     */
    private Integer resolveUserId(String username) {
        if (username == null || username.isEmpty()) {
            return null;
        }
        return userDao.findByUsername(username)
                .map(User::getUserId)
                .orElse(null);
    }

    /**
     * Builds an id-to-name lookup for resources in one Stream pass.
     *
     * @return a map of resource id to resource name
     */
    private Map<Integer, String> resourceNameMap() {
        return resourceDao.findAll().stream()
                .collect(Collectors.toMap(CampusResource::getId, CampusResource::getName, (a, b) -> a));
    }

    /**
     * Builds an id-to-username lookup for users in one Stream pass.
     *
     * @return a map of user id to username
     */
    private Map<Integer, String> usernameMap() {
        return userDao.findAll().stream()
                .collect(Collectors.toMap(User::getUserId, User::getUsername, (a, b) -> a));
    }

    private void transitionStatus(ReserveRecord record, ReserveStatus target) {
        if (!record.getStatus().canTransitionTo(target)) {
            throw new InvalidStatusException("Illegal status transition for reservation "
                    + record.getRecordId() + ": " + record.getStatus() + " -> " + target);
        }
        record.setStatus(target);
    }

    private ReserveRecord findReservationById(int recordId) {
        return reserveDao.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation record " + recordId + " not found"));
    }

    /* ---- Student operations ---- */

    /**
     * Submits a new reservation for a resource (student-only).
     * Validates resource availability, time validity, and time conflicts.
     *
     * @param student   the submitting student
     * @param resourceId the id of the resource to reserve
     * @param startTime  the desired reservation start time
     * @param endTime    the desired reservation end time
     * @param remark     a remark for the reservation (cannot be blank)
     * @throws PermissionDeniedException   if the user is not a student
     * @throws ParameterEmptyException      if student or times is null, or remark is blank
     * @throws ResourceNotFoundException   if the resource does not exist
     * @throws ResourceOccupiedException   if the resource is not AVAILABLE
     * @throws InvalidTimeException        if the time range is invalid
     * @throws TimeConflictException       if the time range conflicts with existing PASS reservations
     */
    @OperationLog("Submit reservation")
    public void submitReservation(User student, int resourceId,
                                  LocalDateTime startTime, LocalDateTime endTime, String remark) {
        UserService.requireStudent(student);
        ValidationUtil.requireNonNull(student, "Student");
        ValidationUtil.requireNonBlank(remark, "Remark");

        ResourceService resourceService = ResourceService.getInstance();
        CampusResource resource = resourceService.findResourceById(resourceId);
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new ResourceOccupiedException("Resource " + resourceId
                    + " is not available for reservation (current: " + resource.getStatus() + ")");
        }
        requireTimeValid(startTime, endTime);
        requireNoTimeConflict(resourceId, startTime, endTime);

        ReserveRecord record = new ReserveRecord();
        record.setResourceId(resourceId);
        record.setApplicantUserId(student.getUserId());
        record.setApplyTime(LocalDateTime.now());
        record.setReserveStartTime(startTime);
        record.setReserveEndTime(endTime);
        record.setStatus(ReserveStatus.PENDING);
        record.setRemark(remark);
        reserveDao.addWithNextId(record);
        reserveDao.saveAll();
    }

    /**
     * Returns all reservations owned by the given student.
     *
     * @param student the requesting student
     * @return a list of the student's reservations
     * @throws PermissionDeniedException if the user is not a student
     */
    public List<ReserveRecord> getMyReservations(User student) {
        UserService.requireStudent(student);
        return reserveDao.findByApplicantId(student.getUserId());
    }

    /**
     * Cancels a reservation owned by the student. If the reservation was {@link ReserveStatus#PASS},
     * the underlying resource is released back to {@link ResourceStatus#AVAILABLE}.
     *
     * @param student  the requesting student
     * @param recordId the id of the reservation to cancel
     * @throws PermissionDeniedException if the user is not a student or does not own the record
     * @throws ResourceNotFoundException  if the reservation does not exist
     * @throws InvalidStatusException    if the current status cannot transition to CANCEL
     */
    @OperationLog("Cancel reservation")
    public void cancelReservation(User student, int recordId) {
        UserService.requireStudent(student);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId);
        requireReservationOwnership(record, student.getUserId());

        ReserveStatus previousStatus = record.getStatus();
        transitionStatus(record, ReserveStatus.CANCEL);

        if (previousStatus == ReserveStatus.PASS) {
            ResourceService.getInstance().release(record.getResourceId());
        }
        reserveDao.saveAll();
    }

    /* ---- Admin operations ---- */

    /**
     * Returns every reservation in the system (admin-only).
     *
     * @param admin the requesting admin
     * @return a sorted list of all reservations
     * @throws PermissionDeniedException if the user is not an admin
     */
    public List<ReserveRecord> getAllReservations(User admin) {
        UserService.requireAdmin(admin);
        return reserveDao.findAll().stream()
                .sorted(Comparator.comparingInt(ReserveRecord::getRecordId))
                .collect(Collectors.toList());
    }

    /**
     * Approves a {@link ReserveStatus#PENDING} reservation, transitions it to
     * {@link ReserveStatus#PASS}, records the audit time, and occupies the resource.
     *
     * @param admin    the approving admin
     * @param recordId the id of the reservation to approve
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ResourceNotFoundException if the reservation does not exist
     * @throws InvalidStatusException    if the current status cannot transition to PASS
     * @throws ResourceOccupiedException if the resource cannot be occupied
     */
    @OperationLog("Approve reservation")
    public void approveReservation(User admin, int recordId) {
        UserService.requireAdmin(admin);
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId);

        transitionStatus(record, ReserveStatus.PASS);
        record.setAuditTime(LocalDateTime.now());
        ResourceService.getInstance().occupy(record.getResourceId());

        reserveDao.saveAll();
    }

    /**
     * Rejects a {@link ReserveStatus#PENDING} reservation with a reason, transitions it to
     * {@link ReserveStatus#REJECT}, and records the audit time.
     *
     * @param admin        the rejecting admin
     * @param recordId     the id of the reservation to reject
     * @param rejectReason the reason for rejection (cannot be blank)
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ResourceNotFoundException if the reservation does not exist
     * @throws InvalidStatusException    if the current status cannot transition to REJECT
     */
    @OperationLog("Reject reservation")
    public void rejectReservation(User admin, int recordId, String rejectReason) {
        UserService.requireAdmin(admin);
        ValidationUtil.requireNonBlank(rejectReason, "Reject reason");
        requireReservationExists(recordId);
        ReserveRecord record = findReservationById(recordId);

        transitionStatus(record, ReserveStatus.REJECT);
        record.setRejectReason(rejectReason);
        record.setAuditTime(LocalDateTime.now());

        reserveDao.saveAll();
    }

    /**
     * Returns all {@link ReserveStatus#PENDING} reservations (admin-only).
     *
     * @param admin the requesting admin
     * @return a list of pending reservations
     * @throws PermissionDeniedException if the user is not an admin
     */
    public List<ReserveRecord> getPendingReservations(User admin) {
        UserService.requireAdmin(admin);
        return reserveDao.findByStatus(ReserveStatus.PENDING);
    }

    /**
     * Searches reservations by a combination of optional filters.
     * Any filter that is {@code null} or empty is ignored.
     *
     * @param resourceId the resource id filter (nullable)
     * @param applicant  the applicant username filter (nullable or empty)
     * @param status     the reservation status filter (nullable)
     * @return a sorted list of matching reservations
     */
    public List<ReserveRecord> searchReservations(Integer resourceId,
                                                  String applicant, ReserveStatus status) {
        Integer applicantId = resolveUserId(applicant);
        if (applicant != null && !applicant.isEmpty() && applicantId == null) {
            return Collections.emptyList();
        }
        return reserveDao.search(resourceId, applicantId, status);
    }

    /* ---- Statistics operations (admin-only) ---- */

    /**
     * Aggregates reservation statistics per resource using Stream grouping.
     * Resource names are resolved through an id-to-name map built in a single Stream pass;
     * a deleted resource is reported with the placeholder name "[DELETED_RESOURCE]".
     * One {@link ResourceStatDTO} is produced per resource id found in the records,
     * sorted by pass count descending so the hottest resources appear first.
     *
     * @param admin the requesting admin
     * @return a list of per-resource statistics
     * @throws PermissionDeniedException if the user is not an admin
     */
    public List<ResourceStatDTO> getResourceStatistics(User admin) {
        UserService.requireAdmin(admin);
        return ThreadPoolUtil.submitAndGet(() -> {
            Map<Integer, Map<ReserveStatus, Long>> grouped = reserveDao.findAll().stream()
                    .collect(Collectors.groupingBy(ReserveRecord::getResourceId,
                            Collectors.groupingBy(ReserveRecord::getStatus, Collectors.counting())));

            Map<Integer, String> names = resourceNameMap();
            return grouped.entrySet().stream()
                    .map(entry -> {
                        int resourceId = entry.getKey();
                        Map<ReserveStatus, Long> counts = entry.getValue();
                        String name = names.getOrDefault(resourceId, "[DELETED_RESOURCE]");
                        long total = counts.values().stream().mapToLong(Long::longValue).sum();
                        long pass = counts.getOrDefault(ReserveStatus.PASS, 0L);
                        long reject = counts.getOrDefault(ReserveStatus.REJECT, 0L);
                        long cancel = counts.getOrDefault(ReserveStatus.CANCEL, 0L);
                        double rate = total == 0 ? 0.0 : (double) pass / total;
                        return new ResourceStatDTO(resourceId, name, total, pass, reject, cancel, rate);
                    })
                    .sorted(Comparator.comparingLong(ResourceStatDTO::getPassCount).reversed())
                    .collect(Collectors.toList());
        });
    }

    /**
     * Returns the top-N hottest resources ranked by approval count (descending).
     * Reuses {@link #getResourceStatistics(User)} which is already sorted by pass count,
     * then truncates with {@code limit(n)}.
     *
     * @param admin the requesting admin
     * @param topN  the number of top resources to return, must be positive
     * @return a list of at most {@code topN} resource stat DTOs
     * @throws PermissionDeniedException if the user is not an admin
     * @throws ParameterEmptyException  if topN is not positive
     */
    public List<ResourceStatDTO> getHotResources(User admin, int topN) {
        UserService.requireAdmin(admin);
        if (topN <= 0) {
            throw new ParameterEmptyException("Top-N must be a positive number");
        }
        return getResourceStatistics(admin).stream()
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * Aggregates reservation statistics per applicant user id using Stream grouping.
     * Usernames are resolved through an id-to-name map built in a single Stream pass;
     * a deleted user is reported with the placeholder name "[DELETED_RESOURCE]".
     * One {@link UserStatDTO} is produced per user id found in the records,
     * sorted by total applications descending so the most active users appear first.
     *
     * @param admin the requesting admin
     * @return a list of per-user statistics
     * @throws PermissionDeniedException if the user is not an admin
     */
    public List<UserStatDTO> getUserStatistics(User admin) {
        UserService.requireAdmin(admin);
        return ThreadPoolUtil.submitAndGet(() -> {
            Map<Integer, Map<ReserveStatus, Long>> grouped = reserveDao.findAll().stream()
                    .collect(Collectors.groupingBy(ReserveRecord::getApplicantUserId,
                            Collectors.groupingBy(ReserveRecord::getStatus, Collectors.counting())));

            Map<Integer, String> names = usernameMap();
            return grouped.entrySet().stream()
                    .map(entry -> {
                        int userId = entry.getKey();
                        Map<ReserveStatus, Long> counts = entry.getValue();
                        String name = names.getOrDefault(userId, "[DELETED_USER]");
                        long total = counts.values().stream().mapToLong(Long::longValue).sum();
                        long pass = counts.getOrDefault(ReserveStatus.PASS, 0L);
                        long reject = counts.getOrDefault(ReserveStatus.REJECT, 0L);
                        long cancel = counts.getOrDefault(ReserveStatus.CANCEL, 0L);
                        return new UserStatDTO(userId, name, total, pass, reject, cancel);
                    })
                    .sorted(Comparator.comparingLong(UserStatDTO::getTotalApplyCount).reversed())
                    .collect(Collectors.toList());
        });
    }

    /**
     * Returns a global overview of reservation status counts.
     * All four {@link ReserveStatus} values are emitted even when their count is zero.
     *
     * @param admin the requesting admin
     * @return a list of status-to-count DTOs
     * @throws PermissionDeniedException if the user is not an admin
     */
    public List<StatusStatDTO> getStatusOverview(User admin) {
        UserService.requireAdmin(admin);
        return ThreadPoolUtil.submitAndGet(() -> {
            Map<ReserveStatus, Long> counts = reserveDao.findAll().stream()
                    .collect(Collectors.groupingBy(ReserveRecord::getStatus, Collectors.counting()));

            return Arrays.stream(ReserveStatus.values())
                    .map(status -> new StatusStatDTO(status, counts.getOrDefault(status, 0L)))
                    .collect(Collectors.toList());
        });
    }
}