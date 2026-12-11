package com.zhaoyuyang.crs.support;

import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.ReserveRecordDao;
import com.zhaoyuyang.crs.dao.ResourceDao;
import com.zhaoyuyang.crs.dao.UserDao;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.enums.UserRole;

import java.time.LocalDateTime;
import java.util.ArrayList;

public final class TestHarness {

    private TestHarness() {
    }

    public static void clearAll() {
        UserDao userDao = DaoFactory.getUserDao();
        for (User user : new ArrayList<>(userDao.findAll())) {
            userDao.removeById(user.getUserId());
        }
        userDao.saveAll();

        ResourceDao resourceDao = DaoFactory.getResourceDao();
        for (CampusResource resource : new ArrayList<>(resourceDao.findAll())) {
            resourceDao.removeById(resource.getId());
        }
        resourceDao.saveAll();

        ReserveRecordDao reserveRecordDao = DaoFactory.getReserveRecordDao();
        for (ReserveRecord record : new ArrayList<>(reserveRecordDao.findAll())) {
            reserveRecordDao.removeById(record.getRecordId());
        }
        reserveRecordDao.saveAll();
    }

    public static User admin(String username) {
        return new User(0, username, "pass123", UserRole.ADMIN, LocalDateTime.now());
    }

    public static User student(String username) {
        return new User(0, username, "pass123", UserRole.STUDENT, LocalDateTime.now());
    }

    public static User persistAdmin(String username) {
        User user = admin(username);
        UserDao userDao = DaoFactory.getUserDao();
        userDao.addWithNextId(user);
        userDao.saveAll();
        return user;
    }

    public static User persistStudent(String username) {
        User user = student(username);
        UserDao userDao = DaoFactory.getUserDao();
        userDao.addWithNextId(user);
        userDao.saveAll();
        return user;
    }

    public static CampusResource persistResource(int id, ResourceType type, ResourceStatus status) {
        CampusResource resource = new CampusResource(id, "resource-" + id, type, status,
                "location-" + id, "description-" + id);
        ResourceDao resourceDao = DaoFactory.getResourceDao();
        resourceDao.add(resource);
        resourceDao.saveAll();
        return resource;
    }

    public static ReserveRecord persistRecord(int recordId, int resourceId, int applicantUserId,
                                              LocalDateTime start, LocalDateTime end,
                                              ReserveStatus status) {
        ReserveRecord record = new ReserveRecord(recordId, resourceId, applicantUserId,
                LocalDateTime.now(), start, end, status, "test-remark");
        ReserveRecordDao reserveRecordDao = DaoFactory.getReserveRecordDao();
        reserveRecordDao.add(record);
        reserveRecordDao.saveAll();
        return record;
    }

    public static LocalDateTime future(int days) {
        return LocalDateTime.now().plusDays(days);
    }
}