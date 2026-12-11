package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.InvalidStatusException;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PermissionDeniedException;
import com.zhaoyuyang.crs.exception.ResourceAlreadyExistsException;
import com.zhaoyuyang.crs.exception.ResourceNotFoundException;
import com.zhaoyuyang.crs.exception.ResourceOccupiedException;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ResourceServiceTest {

    private final ResourceService service = ResourceService.getInstance();

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    @Test
    public void addResourceForcesAvailableAndPersists() {
        User admin = TestHarness.persistAdmin("a");
        CampusResource resource = new CampusResource(1, "room", ResourceType.CLASSROOM,
                ResourceStatus.OCCUPIED, "b1", "desc");
        service.addResource(admin, resource);
        assertEquals(ResourceStatus.AVAILABLE, resource.getStatus());
        assertEquals(ResourceStatus.AVAILABLE, service.findResourceById(1).getStatus());
    }

    @Test(expected = PermissionDeniedException.class)
    public void addResourceRejectsNonAdmin() {
        User student = TestHarness.persistStudent("s");
        service.addResource(student, new CampusResource(1, "r", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "l", "d"));
    }

    @Test(expected = ResourceAlreadyExistsException.class)
    public void addResourceDuplicateIdFails() {
        User admin = TestHarness.persistAdmin("a");
        service.addResource(admin, new CampusResource(1, "r1", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "l", "d"));
        service.addResource(admin, new CampusResource(1, "r2", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "l", "d"));
    }

    @Test(expected = ParameterEmptyException.class)
    public void addResourceBlankNameFails() {
        User admin = TestHarness.persistAdmin("a");
        service.addResource(admin, new CampusResource(1, "   ", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "l", "d"));
    }

    @Test
    public void getAllResourcesRequiresAdmin() {
        User admin = TestHarness.persistAdmin("a");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        List<CampusResource> all = service.getAllResources(admin);
        assertEquals(1, all.size());
    }

    @Test(expected = PermissionDeniedException.class)
    public void getAllResourcesRejectsStudent() {
        service.getAllResources(TestHarness.student("s"));
    }

    @Test(expected = ResourceNotFoundException.class)
    public void findResourceByIdUnknownFails() {
        service.findResourceById(99);
    }

    @Test
    public void updateResourceModifiesPersistedEntity() {
        User admin = TestHarness.persistAdmin("a");
        service.addResource(admin, new CampusResource(1, "old", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "l1", "d1"));
        CampusResource existing = service.findResourceById(1);
        existing.setName("new");
        existing.setType(ResourceType.LAB);
        existing.setLocation("l2");
        service.updateResource(admin, existing);
        CampusResource loaded = service.findResourceById(1);
        assertEquals("new", loaded.getName());
        assertEquals(ResourceType.LAB, loaded.getType());
        assertEquals("l2", loaded.getLocation());
    }

    @Test
    public void deleteAvailableResourceWithoutReservationsSucceeds() {
        User admin = TestHarness.persistAdmin("a");
        service.addResource(admin, new CampusResource(1, "r", ResourceType.CLASSROOM,
                ResourceStatus.AVAILABLE, "l", "d"));
        service.deleteResource(admin, 1);
        assertFalse(DaoFactory_getResourceDao_exists(1));
    }

    @Test(expected = ResourceOccupiedException.class)
    public void deleteResourceWithPassReservationFails() {
        User admin = TestHarness.persistAdmin("a");
        User student = TestHarness.persistStudent("s");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        TestHarness.persistRecord(1, 1, student.getUserId(),
                TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS);
        service.deleteResource(admin, 1);
    }

    @Test(expected = ResourceOccupiedException.class)
    public void deleteOccupiedResourceFails() {
        User admin = TestHarness.persistAdmin("a");
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.OCCUPIED);
        service.deleteResource(admin, 1);
    }

    @Test
    public void occupyAndReleaseTransitionStatus() {
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        service.occupy(1);
        assertEquals(ResourceStatus.OCCUPIED, service.findResourceById(1).getStatus());
        service.release(1);
        assertEquals(ResourceStatus.AVAILABLE, service.findResourceById(1).getStatus());
    }

    @Test(expected = ResourceOccupiedException.class)
    public void occupyNonAvailableFails() {
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.OCCUPIED);
        service.occupy(1);
    }

    @Test(expected = InvalidStatusException.class)
    public void releaseNonOccupiedFails() {
        TestHarness.persistResource(1, ResourceType.CLASSROOM, ResourceStatus.AVAILABLE);
        service.release(1);
    }

    @Test(expected = ResourceNotFoundException.class)
    public void occupyUnknownResourceFails() {
        service.occupy(99);
    }

    private boolean DaoFactory_getResourceDao_exists(int id) {
        return com.zhaoyuyang.crs.dao.DaoFactory.getResourceDao().existsById(id);
    }
}