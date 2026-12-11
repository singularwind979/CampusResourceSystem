package com.zhaoyuyang.crs;

import com.zhaoyuyang.crs.util.ThreadPoolUtil;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        com.zhaoyuyang.crs.common.ResultTest.class,
        com.zhaoyuyang.crs.enums.ReserveStatusTest.class,
        com.zhaoyuyang.crs.util.ValidationUtilTest.class,
        com.zhaoyuyang.crs.util.ObjectReflectUtilTest.class,
        com.zhaoyuyang.crs.util.ConfigUtilTest.class,
        com.zhaoyuyang.crs.dao.DaoFactoryTest.class,
        com.zhaoyuyang.crs.dao.FileUserDaoTest.class,
        com.zhaoyuyang.crs.dao.FileResourceDaoTest.class,
        com.zhaoyuyang.crs.dao.FileReserveRecordDaoTest.class,
        com.zhaoyuyang.crs.service.UserServiceTest.class,
        com.zhaoyuyang.crs.service.ResourceServiceTest.class,
        com.zhaoyuyang.crs.service.ReserveRecordServiceTest.class,
        com.zhaoyuyang.crs.controller.UserControllerTest.class,
        com.zhaoyuyang.crs.controller.ResourceControllerTest.class,
        com.zhaoyuyang.crs.controller.ReserveRecordControllerTest.class
})
public final class AllTests {

    private static final String[] DATA_FILES = {
            "data/user.txt",
            "data/resource.txt",
            "data/reserve.txt",
            "data/operation_log.txt"
    };

    private static final Map<String, byte[]> BACKUP = new HashMap<>();

    private AllTests() {
    }

    @BeforeClass
    public static void backup() throws IOException {
        for (String relative : DATA_FILES) {
            Path path = Paths.get(relative);
            BACKUP.put(relative, Files.exists(path) ? Files.readAllBytes(path) : null);
        }
    }

    @AfterClass
    public static void restore() throws IOException {
        ThreadPoolUtil.shutdown();
        for (Map.Entry<String, byte[]> entry : BACKUP.entrySet()) {
            Path path = Paths.get(entry.getKey());
            byte[] content = entry.getValue();
            if (content == null) {
                Files.deleteIfExists(path);
            } else {
                Files.createDirectories(path.getParent());
                Files.write(path, content);
            }
        }
    }
}