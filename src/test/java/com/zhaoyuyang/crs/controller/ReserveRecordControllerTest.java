package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.dto.ResourceStatDTO;
import com.zhaoyuyang.crs.dto.StatusStatDTO;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.dto.UserStatDTO;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ReserveRecordControllerTest {

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    private User setup() {
        TestHarness.persistAdmin("admin");
        User student = TestHarness.persistStudent("student");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        return student;
    }

    @Test
    public void submitSuccessReturnsSuccessResult() {
        User student = setup();
        Result<Void> result = ReserveRecordController.submit(student, 1,
                TestHarness.future(1), TestHarness.future(2), "need room");
        assertTrue(result.isSuccess());
    }

    @Test
    public void submitOccupiedResourceReturnsFailWithoutCallingService() {
        User student = TestHarness.persistStudent("s");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.OCCUPIED);
        Result<Void> result = ReserveRecordController.submit(student, 1,
                TestHarness.future(1), TestHarness.future(2), "r");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("available"));
    }

    @Test
    public void submitUnknownResourceReturnsFail() {
        User student = TestHarness.persistStudent("s");
        Result<Void> result = ReserveRecordController.submit(student, 99,
                TestHarness.future(1), TestHarness.future(2), "r");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    public void submitInvalidTimeReturnsFail() {
        User student = setup();
        Result<Void> result = ReserveRecordController.submit(student, 1,
                TestHarness.future(2), TestHarness.future(1), "r");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("time"));
    }

    @Test
    public void submitConflictReturnsFail() {
        User student = setup();
        TestHarness.persistRecord(1, 1, student.getUserId(),
                TestHarness.future(1), TestHarness.future(3), ReserveStatus.PASS);
        Result<Void> result = ReserveRecordController.submit(student, 1,
                TestHarness.future(2), TestHarness.future(4), "r");
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("conflict"));
    }

    @Test
    public void approveAndRejectFlowThroughResults() {
        User admin = TestHarness.persistAdmin("admin");
        User student = setup();
        TestHarness.persistResource(2, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        ReserveRecordController.submit(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = ReserveRecordController.getMy(student).getData().get(0).getRecordId();

        assertTrue(ReserveRecordController.approve(admin, recordId).isSuccess());
        assertEquals(ReserveStatus.PASS,
                ReserveRecordController.getAll(admin).getData().get(0).getStatus());

        ReserveRecordController.submit(student, 2, TestHarness.future(4), TestHarness.future(5), "r2");
        int secondId = ReserveRecordController.getMy(student).getData().get(0).getRecordId();
        Result<Void> rejected = ReserveRecordController.reject(admin, secondId, "nope");
        assertTrue(rejected.isSuccess());
        assertTrue(rejected.getMessage().contains("nope"));
    }

    @Test
    public void approveByStudentReturnsFail() {
        User student = setup();
        ReserveRecordController.submit(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = ReserveRecordController.getMy(student).getData().get(0).getRecordId();
        Result<Void> result = ReserveRecordController.approve(student, recordId);
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("permission"));
    }

    @Test
    public void rejectBlankReasonReturnsFail() {
        User admin = TestHarness.persistAdmin("a");
        User student = setup();
        ReserveRecordController.submit(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = ReserveRecordController.getMy(student).getData().get(0).getRecordId();
        assertTrue(ReserveRecordController.reject(admin, recordId, "   ").isFail());
    }

    @Test
    public void cancelByNonOwnerReturnsFail() {
        User student1 = setup();
        User student2 = TestHarness.persistStudent("student2");
        ReserveRecordController.submit(student1, 1, TestHarness.future(1), TestHarness.future(2), "r");
        int recordId = ReserveRecordController.getMy(student1).getData().get(0).getRecordId();
        Result<Void> result = ReserveRecordController.cancel(student2, recordId);
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("permission"));
    }

    @Test
    public void getMyRejectsNonStudentAndAllRejectsNonAdmin() {
        assertTrue(ReserveRecordController.getMy(TestHarness.admin("a")).isFail());
        assertTrue(ReserveRecordController.getAll(TestHarness.student("s")).isFail());
    }

    @Test
    public void getPendingFiltersPendingOnly() {
        User admin = TestHarness.persistAdmin("a");
        User student = setup();
        ReserveRecordController.submit(student, 1, TestHarness.future(1), TestHarness.future(2), "r");
        Result<List<ReserveRecord>> pending = ReserveRecordController.getPending(admin);
        assertTrue(pending.isSuccess());
        assertEquals(1, pending.getData().size());
    }

    @Test
    public void searchReturnsSortedMatches() {
        User s1 = TestHarness.persistStudent("s1");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(2, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(3), TestHarness.future(4), ReserveStatus.PASS);
        Result<List<ReserveRecord>> result = ReserveRecordController.search(1, "s1", ReserveStatus.PASS);
        assertTrue(result.isSuccess());
        assertEquals(2, result.getData().size());
        assertEquals(2, result.getData().get(0).getRecordId());
    }

    @Test
    public void statisticsEndpointsRequireAdmin() {
        User student = TestHarness.persistStudent("s");
        assertTrue(ReserveRecordController.resourceStatistics(student).isFail());
        assertTrue(ReserveRecordController.userStatistics(student).isFail());
        assertTrue(ReserveRecordController.statusOverview(student).isFail());
        assertTrue(ReserveRecordController.hotResources(student, 3).isFail());
    }

    @Test
    public void statisticsEndpointsSucceedForAdmin() {
        User admin = TestHarness.persistAdmin("a");
        User s1 = TestHarness.persistStudent("s1");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, s1.getUserId(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);

        Result<List<ResourceStatDTO>> rs = ReserveRecordController.resourceStatistics(admin);
        assertTrue(rs.isSuccess());
        assertEquals(1, rs.getData().size());

        Result<List<UserStatDTO>> us = ReserveRecordController.userStatistics(admin);
        assertTrue(us.isSuccess());
        assertEquals(1, us.getData().size());

        Result<List<StatusStatDTO>> so = ReserveRecordController.statusOverview(admin);
        assertTrue(so.isSuccess());
        assertEquals(ReserveStatus.values().length, so.getData().size());

        Result<List<ResourceStatDTO>> hot = ReserveRecordController.hotResources(admin, 1);
        assertTrue(hot.isSuccess());
        assertEquals(1, hot.getData().size());
    }

    @Test
    public void hotResourcesNonPositiveTopNReturnsFail() {
        User admin = TestHarness.persistAdmin("a");
        Result<List<ResourceStatDTO>> result = ReserveRecordController.hotResources(admin, 0);
        assertTrue(result.isFail());
    }
}