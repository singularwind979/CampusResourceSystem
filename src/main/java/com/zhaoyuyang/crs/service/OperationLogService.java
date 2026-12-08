package com.zhaoyuyang.crs.service;

import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.OperationLogDao;
import com.zhaoyuyang.crs.entity.OperationLogRecord;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.util.ValidationUtil;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business service layer for operation log queries.
 * Enforces admin-only access and orders results by operation time descending,
 * delegating persistence to {@link OperationLogDao}.
 */
public class OperationLogService {

    private static class Holder {
        private static final OperationLogService INSTANCE = new OperationLogService();
    }

    /**
     * Returns the singleton instance of {@code OperationLogService}.
     *
     * @return the singleton OperationLogService
     */
    public static OperationLogService getInstance() {
        return Holder.INSTANCE;
    }

    private OperationLogService() {
    }

    private final OperationLogDao logDao = DaoFactory.getOperationLogDao();

    /**
     * Returns every operation log in the system (admin-only), newest first.
     *
     * @param admin the requesting admin
     * @return a list of all operation logs sorted by operate time descending
     * @throws com.zhaoyuyang.crs.exception.PermissionDeniedException if the user is not an admin
     */
    public List<OperationLogRecord> getAllLogs(User admin) {
        UserService.requireAdmin(admin);
        return logDao.findAll().stream()
                .sorted(Comparator.comparing(OperationLogRecord::getOperateTime).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Returns every operation log produced by the given user (admin-only), newest first.
     *
     * @param admin    the requesting admin
     * @param username the operator username to filter by
     * @return a list of matching operation logs sorted by operate time descending
     * @throws com.zhaoyuyang.crs.exception.PermissionDeniedException if the user is not an admin
     * @throws ParameterEmptyException                                if the username is blank
     */
    public List<OperationLogRecord> getLogsByUsername(User admin, String username) {
        UserService.requireAdmin(admin);
        ValidationUtil.requireNonBlank(username, "Username");
        return logDao.findByUsername(username).stream()
                .sorted(Comparator.comparing(OperationLogRecord::getOperateTime).reversed())
                .collect(Collectors.toList());
    }
}