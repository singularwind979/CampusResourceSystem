package com.zhaoyuyang.crs.controller;

import com.zhaoyuyang.crs.exception.BusinessException;
import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.entity.OperationLogRecord;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.exception.ParameterEmptyException;
import com.zhaoyuyang.crs.exception.PermissionDeniedException;
import com.zhaoyuyang.crs.service.OperationLogService;

import java.util.List;

/**
 * MVC Controller for operation log queries.
 * Orchestrates {@link OperationLogService} calls,
 * wraps outcomes into {@link Result},
 * and translates business exceptions into user-friendly messages.
 * Log queries are admin-only; students have no access path to this controller.
 */
public final class OperationLogController {

    private static final OperationLogService logService = OperationLogService.getInstance();

    private OperationLogController() {
    }

    /**
     * Returns every operation log in the system (admin-only), newest first.
     *
     * @param admin the requesting admin
     * @return a {@link Result} containing the operation log list on success
     */
    public static Result<List<OperationLogRecord>> getAll(User admin) {
        try {
            List<OperationLogRecord> list = logService.getAllLogs(admin);
            return Result.success("Found " + list.size() + " operation log records", list);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * Returns every operation log produced by the given user (admin-only), newest first.
     *
     * @param admin    the requesting admin
     * @param username the operator username to filter by
     * @return a {@link Result} containing the matching operation log list on success
     */
    public static Result<List<OperationLogRecord>> getByUsername(User admin, String username) {
        try {
            List<OperationLogRecord> list = logService.getLogsByUsername(admin, username);
            return Result.success("Found " + list.size() + " operation log records for \"" + username + "\"", list);
        } catch (PermissionDeniedException e) {
            return Result.fail("Permission denied: " + e.getMessage());
        } catch (ParameterEmptyException e) {
            return Result.fail("Invalid input: " + e.getMessage());
        } catch (BusinessException e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }
}