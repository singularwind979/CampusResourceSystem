package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ResourceControllerTest {

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    private CampusResource resource(int id, ResourceStatus status) {
        return new CampusResource(id, "r" + id, ResourceType.CLASSROOM, status, "l" + id, "d" + id);
    }

    @Test
    public void getAllRequiresAdminAndSortsById() {
        User admin = TestHarness.persistAdmin("a");
        TestHarness.persistResource(2, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        Result<List<CampusResource>> result = ResourceController.getAll(admin);
        assertTrue(result.isSuccess());
        assertEquals(2, result.getData().size());
        assertEquals(1, result.getData().get(0).getId());
        assertEquals(2, result.getData().get(1).getId());
    }

    @Test
    public void getAllStudentReturnsFail() {
        Result<List<CampusResource>> result = ResourceController.getAll(TestHarness.student("s"));
        assertTrue(result.isFail());
        assertTrue(result.getMessage().toLowerCase().contains("permission"));
    }

    @Test
    public void getAllAvailableReturnsOnlyAvailable() {
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistResource(2, ResourceType.CLASSROOM, ResourceStatus.OCCUPIED);
        Result<List<CampusResource>> result = ResourceController.getAllAvailable();
        assertTrue(result.isSuccess());
        assertEquals(1, result.getData().size());
        assertEquals(1, result.getData().get(0).getId());
    }

    @Test
    public void findByIdSuccessAndNotFound() {
        User admin = TestHarness.persistAdmin("a");
        ResourceController.add(admin, resource(1, ResourceStatus.AVAILABLE));
        Result<CampusResource> found = ResourceController.findById(1);
        assertTrue(found.isSuccess());
        assertEquals("r1", found.getData().getName());

        Result<CampusResource> missing = ResourceController.findById(99);
        assertTrue(missing.isFail());
        assertTrue(missing.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    public void addResourceAdminSucceedsAndStudentFails() {
        User admin = TestHarness.persistAdmin("a");
        Result<Void> added = ResourceController.add(admin, resource(1, ResourceStatus.AVAILABLE));
        assertTrue(added.isSuccess());
        assertTrue(ResourceController.findById(1).isSuccess());

        Result<Void> denied = ResourceController.add(TestHarness.student("s"), resource(2, ResourceStatus.AVAILABLE));
        assertTrue(denied.isFail());
        assertTrue(denied.getMessage().toLowerCase().contains("permission"));
    }

    @Test
    public void addDuplicateReturnsFail() {
        User admin = TestHarness.persistAdmin("a");
        ResourceController.add(admin, resource(1, ResourceStatus.AVAILABLE));
        Result<Void> dup = ResourceController.add(admin, resource(1, ResourceStatus.AVAILABLE));
        assertTrue(dup.isFail());
        assertTrue(dup.getMessage().toLowerCase().contains("exists"));
    }

    @Test
    public void updateModifiesAndMissingReturnsFail() {
        User admin = TestHarness.persistAdmin("a");
        ResourceController.add(admin, resource(1, ResourceStatus.AVAILABLE));
        CampusResource existing = ResourceController.findById(1).getData();
        existing.setName("renamed");
        existing.setType(ResourceType.LAB);
        Result<Void> updated = ResourceController.update(admin, existing);
        assertTrue(updated.isSuccess());
        assertEquals("renamed", ResourceController.findById(1).getData().getName());

        Result<Void> missing = ResourceController.update(admin,
                new CampusResource(99, "x", ResourceType.LAB, ResourceStatus.AVAILABLE, "L", "D"));
        assertTrue(missing.isFail());
    }

    @Test
    public void deleteSuccessAndOccupiedAndNotFound() {
        User admin = TestHarness.persistAdmin("a");
        ResourceController.add(admin, resource(1, ResourceStatus.AVAILABLE));
        assertTrue(ResourceController.delete(admin, 1).isSuccess());
        assertTrue(ResourceController.findById(1).isFail());

        TestHarness.persistResource(2, ResourceType.CLASSROOM, ResourceStatus.OCCUPIED);
        Result<Void> occupied = ResourceController.delete(admin, 2);
        assertTrue(occupied.isFail());
        assertTrue(occupied.getMessage().toLowerCase().contains("occupied"));

        Result<Void> missing = ResourceController.delete(admin, 99);
        assertTrue(missing.isFail());
    }
}