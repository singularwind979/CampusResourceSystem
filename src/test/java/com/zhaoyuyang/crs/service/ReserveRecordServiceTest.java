package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.dto.ResourceStatDTO;
import com.zhaoyuyang.crs.dto.StatusStatDTO;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.dto.UserStatDTO;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.exception.InvalidStatusException;
import com.zhaoyuyang.crs.exception.InvalidTimeException;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PermissionDeniedException;
import com.zhaoyuyang.crs.exception.ResourceNotFoundException;
import com.zhaoyuyang.crs.exception.ResourceOccupiedException;
import com.zhaoyuyang.crs.exception.TimeConflictException;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ReserveRecordServiceTest {

    private final ReserveRecordService service = ReserveRecordService.getInstance();
    private final ResourceService resourceService = ResourceService.getInstance();

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    private User setupAdminStudentResource() {
        TestHarness.persistAdmin("admin");
        User student = TestHarness.persistStudent("student");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        return student;
    }

    @Test
    public void submitCreatesPendingRecord() {
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "need room");
        List<ReserveRecord> mine = service.getMyReservations(student);
        assertEquals(1, mine.size());
        ReserveRecord record = mine.get(0);
        assertEquals(ReserveStatus.PENDING, record.getStatus());
        assertEquals(1, record.getResourceId());
        assertEquals(student.getUserId(), record.getApplicantUserId());
        assertNotNull(record.getApplyTime());
    }

    @Test(expected = PermissionDeniedException.class)
    public void submitRejectsNonStudent() {
        User admin = TestHarness.persistAdmin("a");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        service.submitReservation(admin, 1, TestHarness.future(1), TestHarness.future(2), "r");
    }

    @Test(expected = ResourceNotFoundException.class)
    public void submitUnknownResourceFails() {
        User student = TestHarness.persistStudent("s");
        service.submitReservation(student, 99, TestHarness.future(1), TestHarness.future(2), "r");
    }

    @Test(expected = ResourceOccupiedException.class)
    public void submitNonAvailableResourceFails() {
        User student = TestHarness.persistStudent("s");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.OCCUPIED);
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
    }

    @Test(expected = InvalidTimeException.class)
    public void submitStartAfterEndFails() {
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(2), TestHarness.future(1), "r");
    }

    @Test(expected = InvalidTimeException.class)
    public void submitEndBeforeNowFails() {
        User student = setupAdminStudentResource();
        LocalDateTime start = LocalDateTime.now().minusDays(2);
        LocalDateTime end = LocalDateTime.now().minusDays(1);
        service.submitReservation(student, 1, start, end, "r");
    }

    @Test(expected = TimeConflictException.class)
    public void submitOverlappingPassReservationFails() {
        User student = setupAdminStudentResource();
        TestHarness.persistRecord(1, 1, student.getUserId(),
                TestHarness.future(1), TestHarness.future(3), ReserveStatus.PASS);
        service.submitReservation(student, 1, TestHarness.future(2), TestHarness.future(4), "r");
    }

    @Test
    public void submitNonOverlappingPassReservationSucceeds() {
        User student = setupAdminStudentResource();
        TestHarness.persistRecord(1, 1, student.getUserId(),
                TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        service.submitReservation(student, 1, TestHarness.future(3), TestHarness.future(4), "r");
        List<ReserveRecord> mine = service.getMyReservations(student);
        assertEquals(2, mine.size());
        assertTrue(mine.stream().anyMatch(r -> r.getStatus() == ReserveStatus.PENDING
                && "r".equals(r.getRemark())));
    }

    @Test(expected = ParameterEmptyException.class)
    public void submitBlankRemarkFails() {
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "   ");
    }

    @Test
    public void approvePendingPassesAndOccupiesResource() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();

        service.approveReservation(admin, recordId);

        assertEquals(ReserveStatus.PASS, service.getAllReservations(admin).get(0).getStatus());
        assertEquals(ResourceStatus.OCCUPIED, resourceService.findResourceById(1).getStatus());
    }

    @Test(expected = PermissionDeniedException.class)
    public void approveRejectsNonAdmin() {
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.approveReservation(student, recordId);
    }

    @Test(expected = InvalidStatusException.class)
    public void approveAlreadyPassedFails() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.approveReservation(admin, recordId);
        service.approveReservation(admin, recordId);
    }

    @Test
    public void rejectPendingSetsReasonAndAuditTime() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();

        service.rejectReservation(admin, recordId, "too late");

        ReserveRecord record = service.getAllReservations(admin).get(0);
        assertEquals(ReserveStatus.REJECT, record.getStatus());
        assertEquals("too late", record.getRejectReason());
        assertNotNull(record.getAuditTime());
        assertEquals(ResourceStatus.AVAILABLE, resourceService.findResourceById(1).getStatus());
    }

    @Test(expected = ParameterEmptyException.class)
    public void rejectBlankReasonFails() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.rejectReservation(admin, recordId, "   ");
    }

    @Test(expected = InvalidStatusException.class)
    public void rejectAlreadyPassedFails() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.approveReservation(admin, recordId);
        service.rejectReservation(admin, recordId, "x");
    }

    @Test
    public void cancelPendingByOwnerSucceeds() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.cancelReservation(student, recordId);
        assertEquals(ReserveStatus.CANCEL, service.getAllReservations(admin).get(0).getStatus());
    }

    @Test
    public void cancelPassReleasesResource() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.approveReservation(admin, recordId);
        assertEquals(ResourceStatus.OCCUPIED, resourceService.findResourceById(1).getStatus());

        service.cancelReservation(student, recordId);

        assertEquals(ReserveStatus.CANCEL, service.getAllReservations(admin).get(0).getStatus());
        assertEquals(ResourceStatus.AVAILABLE, resourceService.findResourceById(1).getStatus());
    }

    @Test(expected = PermissionDeniedException.class)
    public void cancelByNonOwnerFails() {
        User student1 = setupAdminStudentResource();
        User student2 = TestHarness.persistStudent("student2");
        service.submitReservation(student1, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student1).get(0).getRecordId();
        service.cancelReservation(student2, recordId);
    }

    @Test(expected = PermissionDeniedException.class)
    public void cancelByNonStudentFails() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.cancelReservation(admin, recordId);
    }

    @Test(expected = InvalidStatusException.class)
    public void cancelTerminalStatusFails() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = service.getMyReservations(student).get(0).getRecordId();
        service.rejectReservation(admin, recordId, "x");
        service.cancelReservation(student, recordId);
    }

    @Test(expected = PermissionDeniedException.class)
    public void getMyReservationsRejectsNonStudent() {
        service.getMyReservations(TestHarness.admin("a"));
    }

    @Test(expected = PermissionDeniedException.class)
    public void getAllReservationsRejectsNonAdmin() {
        service.getAllReservations(TestHarness.student("s"));
    }

    @Test
    public void getPendingReservationsFiltersByStatus() {
        User admin = TestHarness.persistAdmin("a");
        User student = setupAdminStudentResource();
        service.submitReservation(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        assertEquals(1, service.getPendingReservations(admin).size());

        int recordId = service.getPendingReservations(admin).get(0).getRecordId();
        service.approveReservation(admin, recordId);
        assertTrue(service.getPendingReservations(admin).isEmpty());
    }

    @Test
    public void searchReservationsCombinesFilters() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        User s2 = TestHarness.persistStudent("s2");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistResource(2, ResourceType.LAB, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(2, 1, s2.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING);
        TestHarness.persistRecord(3, 2, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);

        assertEquals(2, service.searchReservations(1, null, null).size());
        assertEquals(2, service.searchReservations(null, "s1", null).size());
        assertEquals(1, service.searchReservations(1, "s1", null).size());
        assertEquals(1, service.searchReservations(null, null, ReserveStatus.PENDING).size());
        assertEquals(2, service.searchReservations(null, null, ReserveStatus.PASS).size());
        assertTrue(service.searchReservations(99, null, null).isEmpty());
        assertTrue(service.searchReservations(null, "ghost", null).isEmpty());
        assertEquals(3, service.searchReservations(null, null, null).size());
    }

    @Test
    public void resourceStatisticsAggregatesAndSortsByPassDesc() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        User s2 = TestHarness.persistStudent("s2");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistResource(2, ResourceType.LAB, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(2, 1, s2.getUserId(), TestHarness.future(3), TestHarness.future(4), ReserveStatus.PASS);
        TestHarness.persistRecord(3, 2, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(4, 2, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.REJECT);

        List<ResourceStatDTO> stats = service.getResourceStatistics(admin);
        assertEquals(2, stats.size());
        assertEquals(1, stats.get(0).getResourceId());
        assertEquals(2L, stats.get(0).getPassCount());
        assertEquals(2L, stats.get(0).getTotalApplyCount());
        assertEquals(1.0, stats.get(0).getPassRate(), 0.0001);
        assertEquals(2, stats.get(1).getResourceId());
        assertEquals(1L, stats.get(1).getPassCount());
        assertEquals(1L, stats.get(1).getRejectCount());
    }

    @Test
    public void resourceStatisticsReportsDeletedResourcePlaceholder() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        TestHarness.persistRecord(1, 77, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        List<ResourceStatDTO> stats = service.getResourceStatistics(admin);
        assertEquals(1, stats.size());
        assertEquals(77, stats.get(0).getResourceId());
        assertEquals("[DELETED_RESOURCE]", stats.get(0).getResourceName());
    }

    @Test
    public void userStatisticsAggregatesPerApplicant() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(2, 1, s1.getUserId(), TestHarness.future(3), TestHarness.future(4), ReserveStatus.CANCEL);

        List<UserStatDTO> stats = service.getUserStatistics(admin);
        assertEquals(1, stats.size());
        assertEquals(s1.getUserId(), stats.get(0).getUserId());
        assertEquals("s1", stats.get(0).getUsername());
        assertEquals(2L, stats.get(0).getTotalApplyCount());
        assertEquals(1L, stats.get(0).getPassCount());
        assertEquals(1L, stats.get(0).getCancelCount());
    }

    @Test
    public void statusOverviewCountsEveryStatus() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING);
        TestHarness.persistRecord(2, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(3, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);

        List<StatusStatDTO> overview = service.getStatusOverview(admin);
        assertEquals(ReserveStatus.values().length, overview.size());
        for (StatusStatDTO dto : overview) {
            if (dto.getStatus() == ReserveStatus.PASS) {
                assertEquals(2L, dto.getCount());
            } else if (dto.getStatus() == ReserveStatus.PENDING) {
                assertEquals(1L, dto.getCount());
            } else {
                assertEquals(0L, dto.getCount());
            }
        }
    }

    @Test
    public void hotResourcesReturnsTopNByPassCount() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistResource(2, ResourceType.LAB, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(2, 1, s1.getUserId(), TestHarness.future(3), TestHarness.future(4), ReserveStatus.PASS);
        TestHarness.persistRecord(3, 2, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);

        List<ResourceStatDTO> hot = service.getHotResources(admin, 1);
        assertEquals(1, hot.size());
        assertEquals(1, hot.get(0).getResourceId());

        List<ResourceStatDTO> hotTwo = service.getHotResources(admin, 2);
        assertEquals(2, hotTwo.size());
        assertEquals(1, hotTwo.get(0).getResourceId());
    }

    @Test(expected = ParameterEmptyException.class)
    public void hotResourcesNonPositiveTopNFails() {
        User admin = TestHarness.persistAdmin("a");
        service.getHotResources(admin, 0);
    }
}