package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FileReserveRecordDaoTest {

    private final ReserveRecordDao dao = DaoFactory.getReserveRecordDao();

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
        ReserveRecord record = new ReserveRecord(1, 10, 1, LocalDateTime.now(),
                TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r");
        dao.add(record);
        dao.saveAll();

        assertTrue(dao.existsById(1));
        assertTrue(dao.findById(1).isPresent());

        dao.removeById(1);
        dao.saveAll();
        assertFalse(dao.existsById(1));
    }

    @Test
    public void addWithNextIdAssignsSequentialIds() {
        for (int i = 0; i < 3; i++) {
            dao.addWithNextId(new ReserveRecord(0, 10, 1, LocalDateTime.now(),
                    TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r"));
        }
        dao.saveAll();
        assertEquals(3, dao.findAll().size());
        assertEquals(3, dao.getMaxId());
    }

    @Test
    public void findByApplicantIdReturnsOnlyMatching() {
        dao.add(new ReserveRecord(1, 10, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r"));
        dao.add(new ReserveRecord(2, 10, 2, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r"));
        dao.saveAll();

        assertEquals(1, dao.findByApplicantId(1).size());
        assertEquals(1, dao.findByApplicantId(2).size());
        assertTrue(dao.findByApplicantId(99).isEmpty());
    }

    @Test
    public void hasPassReservationDetectsPassOnly() {
        dao.add(new ReserveRecord(1, 10, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r"));
        dao.add(new ReserveRecord(2, 11, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS, "r"));
        dao.saveAll();

        assertFalse(dao.hasPassReservation(10));
        assertTrue(dao.hasPassReservation(11));
        assertFalse(dao.hasPassReservation(99));
    }

    @Test
    public void findByStatusReturnsMatchingSortedByRecordId() {
        dao.add(new ReserveRecord(3, 10, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS, "r"));
        dao.add(new ReserveRecord(1, 10, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS, "r"));
        dao.add(new ReserveRecord(2, 10, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r"));
        dao.saveAll();

        List<ReserveRecord> pass = dao.findByStatus(ReserveStatus.PASS);
        assertEquals(2, pass.size());
        assertEquals(1, pass.get(0).getRecordId());
        assertEquals(3, pass.get(1).getRecordId());
    }

    @Test
    public void searchCombinesOptionalFilters() {
        dao.add(new ReserveRecord(1, 10, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS, "r"));
        dao.add(new ReserveRecord(2, 10, 2, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PASS, "r"));
        dao.add(new ReserveRecord(3, 11, 1, LocalDateTime.now(), TestHarness.future(1), TestHarness.future(2), ReserveStatus.PENDING, "r"));
        dao.saveAll();

        assertEquals(2, dao.search(10, null, null).size());
        assertEquals(2, dao.search(null, 1, null).size());
        assertEquals(1, dao.search(10, 1, null).size());
        assertEquals(1, dao.search(null, null, ReserveStatus.PENDING).size());
        assertEquals(0, dao.search(99, null, null).size());
        assertEquals(3, dao.search(null, null, null).size());
    }
}