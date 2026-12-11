package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FileResourceDaoTest {

    private final ResourceDao dao = DaoFactory.getResourceDao();

    @Before
    public void setUp() {
        TestHarness.clearAll();
    }

    @Test
    public void findAllIsEmptyAfterClear() {
        assertTrue(dao.findAll().isEmpty());
        assertEquals(0, dao.getMaxId());
    }

    @Test
    public void addFindAndRemoveById() {
        CampusResource resource = new CampusResource(10, "lab", ResourceType.LAB,
                ResourceStatus.AVAILABLE, "b1", "d1");
        dao.add(resource);
        dao.saveAll();

        assertTrue(dao.existsById(10));
        assertTrue(dao.findById(10).isPresent());
        assertEquals("lab", dao.findById(10).get().getName());
        assertEquals(10, dao.getMaxId());

        dao.removeById(10);
        dao.saveAll();
        assertFalse(dao.existsById(10));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    public void findByStatusFiltersAndSortsById() {
        dao.add(new CampusResource(2, "r2", ResourceType.CLASSROOM, ResourceStatus.AVAILABLE, "l", "d"));
        dao.add(new CampusResource(1, "r1", ResourceType.CLASSROOM, ResourceStatus.AVAILABLE, "l", "d"));
        dao.add(new CampusResource(3, "r3", ResourceType.LAB, ResourceStatus.OCCUPIED, "l", "d"));
        dao.saveAll();

        List<CampusResource> available = dao.findByStatus(ResourceStatus.AVAILABLE);
        assertEquals(2, available.size());
        assertEquals(1, available.get(0).getId());
        assertEquals(2, available.get(1).getId());

        assertEquals(1, dao.findByStatus(ResourceStatus.OCCUPIED).size());
        assertEquals(2, dao.findByStatus(ResourceStatus.AVAILABLE).size());
    }

    @Test
    public void findAllReturnsDefensiveSnapshot() {
        dao.add(new CampusResource(5, "r5", ResourceType.VENUE, ResourceStatus.AVAILABLE, "l", "d"));
        dao.saveAll();

        List<CampusResource> snapshot = dao.findAll();
        snapshot.clear();
        assertEquals(1, dao.findAll().size());
    }
}