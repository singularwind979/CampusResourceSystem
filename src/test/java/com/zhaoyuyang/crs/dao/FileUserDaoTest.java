package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.UserRole;
import com.zhaoyuyang.crs.support.TestHarness;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FileUserDaoTest {

    private final UserDao dao = DaoFactory.getUserDao();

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
    public void addWithNextIdPersistsAndIsQueryable() {
        User user = new User(0, "alice", "pw", UserRole.STUDENT, LocalDateTime.now());
        dao.addWithNextId(user);
        dao.saveAll();

        assertEquals(1, user.getUserId());
        assertTrue(dao.findById(1).isPresent());
        assertTrue(dao.findByUsername("alice").isPresent());
        assertTrue(dao.existsById(1));
        assertTrue(dao.existsByUsername("alice"));
    }

    @Test
    public void addWithNextIdAssignsSequentialIds() {
        for (int i = 0; i < 3; i++) {
            dao.addWithNextId(new User(0, "user" + i, "pw", UserRole.STUDENT, LocalDateTime.now()));
        }
        dao.saveAll();

        assertEquals(3, dao.findAll().size());
        assertEquals(3, dao.getMaxId());
    }

    @Test
    public void removeByIdDeletesTheEntity() {
        User user = new User(0, "bob", "pw", UserRole.STUDENT, LocalDateTime.now());
        dao.addWithNextId(user);
        dao.saveAll();

        dao.removeById(user.getUserId());
        dao.saveAll();

        assertFalse(dao.existsById(user.getUserId()));
        assertFalse(dao.existsByUsername("bob"));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    public void findByUsernameOfUnknownUserReturnsEmpty() {
        assertFalse(dao.findByUsername("ghost").isPresent());
        assertFalse(dao.existsByUsername("ghost"));
    }

    @Test
    public void findAllReturnsDefensiveSnapshot() {
        dao.addWithNextId(new User(0, "carol", "pw", UserRole.STUDENT, LocalDateTime.now()));
        dao.saveAll();

        List<User> snapshot = dao.findAll();
        snapshot.clear();
        assertEquals(1, dao.findAll().size());
    }

    @Test
    public void addWithNextIdProducesUniqueIdsUnderConcurrency() throws InterruptedException {
        int threadCount = 8;
        int perThread = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        List<Integer> ids = Collections.synchronizedList(new ArrayList<>());

        for (int t = 0; t < threadCount; t++) {
            pool.submit(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                for (int i = 0; i < perThread; i++) {
                    User user = new User(0,
                            "c" + Thread.currentThread().getId() + "_" + i,
                            "pw", UserRole.STUDENT, LocalDateTime.now());
                    dao.addWithNextId(user);
                    ids.add(user.getUserId());
                }
                done.countDown();
            });
        }

        start.countDown();
        assertTrue(done.await(10, java.util.concurrent.TimeUnit.SECONDS));
        pool.shutdown();
        dao.saveAll();

        assertEquals(threadCount * perThread, ids.size());
        Set<Integer> unique = new HashSet<>(ids);
        assertEquals(threadCount * perThread, unique.size());
    }
}