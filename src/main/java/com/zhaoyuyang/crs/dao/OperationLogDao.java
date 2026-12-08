package com.zhaoyuyang.crs.dao;

import com.zhaoyuyang.crs.entity.OperationLogRecord;
import com.zhaoyuyang.crs.util.FileUtil;
import com.zhaoyuyang.crs.serializer.OperationLogSerializer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Data access layer for OperationLogRecord entities, implemented as a static-inner-class singleton.
 * Implements {@link Dao} for PK-based CRUD, plus append-only writing and username-based filtering.
 * No business validation or custom exception throwing.
 */
public class OperationLogDao implements Dao<OperationLogRecord> {

    private static class Holder {
        private static final OperationLogDao INSTANCE = new OperationLogDao();
    }

    /**
     * Returns the singleton instance of {@code OperationLogDao}.
     *
     * @return the singleton OperationLogDao
     */
    public static OperationLogDao getInstance() {
        return Holder.INSTANCE;
    }

    private static final Path PATH = Paths.get("data/operation_log.txt");

    private final List<OperationLogRecord> operationLogs;

    private OperationLogDao() {
        this.operationLogs = FileUtil.loadAllData(PATH, OperationLogSerializer.getInstance());
    }

    /* ---- PK-CRUD (Dao<OperationLogRecord>) ---- */

    /**
     * Returns all operation log records currently in the system.
     *
     * @return an unmodifiable list of all operation log records
     */
    @Override
    public List<OperationLogRecord> findAll() {
        return operationLogs;
    }

    /**
     * Finds an operation log record by its unique log id.
     *
     * @param id the primary key of the log record to find
     * @return an {@link Optional} containing the matching record, or empty if not found
     */
    @Override
    public Optional<OperationLogRecord> findById(int id) {
        return operationLogs.stream()
                .filter(log -> log.getLogId() == id)
                .findFirst();
    }

    /**
     * Checks whether an operation log record with the given id exists.
     *
     * @param id the primary key to check
     * @return {@code true} if a record with that id exists
     */
    @Override
    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    /**
     * Adds a new operation log record to the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param entity the log record to add
     */
    @Override
    public void add(OperationLogRecord entity) {
        operationLogs.add(entity);
    }

    /**
     * Removes the operation log record with the given id from the in-memory list. Changes are persisted when {@link #saveAll()} is called.
     *
     * @param id the primary key of the log record to remove
     */
    @Override
    public void removeById(int id) {
        operationLogs.removeIf(log -> log.getLogId() == id);
    }

    /**
     * Persists the current in-memory operation log list to the data file.
     */
    @Override
    public void saveAll() {
        FileUtil.saveAllData(PATH, operationLogs, OperationLogSerializer.getInstance());
    }

    /**
     * Returns the maximum operation log id currently in use.
     *
     * @return the maximum log id, or 0 if no records exist
     */
    @Override
    public int getMaxId() {
        return operationLogs.stream()
                .mapToInt(OperationLogRecord::getLogId)
                .max()
                .orElse(0);
    }

    /* ---- Convenience queries ---- */

    /**
     * Appends a single log record both to the in-memory list and to the end of
     * the data file, without truncating existing content.
     *
     * @param record the log record to persist
     */
    public void append(OperationLogRecord record) {
        operationLogs.add(record);
        FileUtil.appendLine(PATH, OperationLogSerializer.getInstance().serialize(record));
    }

    /**
     * Returns all operation log records produced by the given user, in storage order.
     *
     * @param username the operator username to filter by
     * @return a list of log records owned by that user
     */
    public List<OperationLogRecord> findByUsername(String username) {
        return operationLogs.stream()
                .filter(log -> username.equals(log.getUsername()))
                .collect(Collectors.toList());
    }
}