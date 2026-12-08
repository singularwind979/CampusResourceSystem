package com.zhaoyuyang.crs.entity;

import java.time.LocalDateTime;

/**
 * OperationLogRecord entity.
 * Represents an operation log entry recorded for an administrator operation.
 * Each entry captures the operator, the invoked method, a human-readable
 * description, snapshots of the input parameters and result, and the
 * exception message when the operation fails.
 */
public class OperationLogRecord {

    private int logId;
    private String username;
    private LocalDateTime operateTime;
    private String methodFullName;
    private String operationDesc;
    private String params;
    private String resultInfo;
    private String exceptionMsg;

    /**
     * Default constructor with no parameters.
     */
    public OperationLogRecord() {
    }

    /**
     * Constructor with parameters.
     *
     * @param logId          the unique identifier of the log entry
     * @param username       the username of the operator
     * @param operateTime    the time when the operation was performed
     * @param methodFullName the fully qualified name of the invoked method
     * @param operationDesc  the human-readable operation description
     * @param params         the snapshot of input parameters
     * @param resultInfo     the snapshot of the return value or success indicator
     * @param exceptionMsg   the exception message, empty string on success
     */
    public OperationLogRecord(int logId, String username, LocalDateTime operateTime,
                              String methodFullName, String operationDesc,
                              String params, String resultInfo, String exceptionMsg) {
        this.logId = logId;
        this.username = username;
        this.operateTime = operateTime;
        this.methodFullName = methodFullName;
        this.operationDesc = operationDesc;
        this.params = params;
        this.resultInfo = resultInfo;
        this.exceptionMsg = exceptionMsg;
    }

    /**
     * Returns the unique identifier of this log entry.
     *
     * @return the log id
     */
    public int getLogId() {
        return logId;
    }

    /**
     * Sets the unique identifier of this log entry.
     *
     * @param logId the new log id
     */
    public void setLogId(int logId) {
        this.logId = logId;
    }

    /**
     * Returns the username of the operator.
     *
     * @return the operator username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username of the operator.
     *
     * @param username the new operator username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the time when the operation was performed.
     *
     * @return the operate time
     */
    public LocalDateTime getOperateTime() {
        return operateTime;
    }

    /**
     * Sets the time when the operation was performed.
     *
     * @param operateTime the new operate time
     */
    public void setOperateTime(LocalDateTime operateTime) {
        this.operateTime = operateTime;
    }

    /**
     * Returns the fully qualified name of the invoked method.
     *
     * @return the method full name
     */
    public String getMethodFullName() {
        return methodFullName;
    }

    /**
     * Sets the fully qualified name of the invoked method.
     *
     * @param methodFullName the new method full name
     */
    public void setMethodFullName(String methodFullName) {
        this.methodFullName = methodFullName;
    }

    /**
     * Returns the human-readable operation description.
     *
     * @return the operation description
     */
    public String getOperationDesc() {
        return operationDesc;
    }

    /**
     * Sets the human-readable operation description.
     *
     * @param operationDesc the new operation description
     */
    public void setOperationDesc(String operationDesc) {
        this.operationDesc = operationDesc;
    }

    /**
     * Returns the snapshot of input parameters.
     *
     * @return the parameter snapshot
     */
    public String getParams() {
        return params;
    }

    /**
     * Sets the snapshot of input parameters.
     *
     * @param params the new parameter snapshot
     */
    public void setParams(String params) {
        this.params = params;
    }

    /**
     * Returns the snapshot of the return value or success indicator.
     *
     * @return the result info
     */
    public String getResultInfo() {
        return resultInfo;
    }

    /**
     * Sets the snapshot of the return value or success indicator.
     *
     * @param resultInfo the new result info
     */
    public void setResultInfo(String resultInfo) {
        this.resultInfo = resultInfo;
    }

    /**
     * Returns the exception message of a failed operation.
     *
     * @return the exception message, or an empty string when the operation succeeded
     */
    public String getExceptionMsg() {
        return exceptionMsg;
    }

    /**
     * Sets the exception message of a failed operation.
     *
     * @param exceptionMsg the new exception message
     */
    public void setExceptionMsg(String exceptionMsg) {
        this.exceptionMsg = exceptionMsg;
    }

    /**
     * Returns a string representation of the operation log record.
     *
     * @return a string in the format: "OperationLogRecord{logId=..., username=..., ...}"
     */
    @Override
    public String toString() {
        return "OperationLogRecord{" +
                "logId=" + logId +
                ", username='" + username + '\'' +
                ", operateTime=" + operateTime +
                ", methodFullName='" + methodFullName + '\'' +
                ", operationDesc='" + operationDesc + '\'' +
                ", params='" + params + '\'' +
                ", resultInfo='" + resultInfo + '\'' +
                ", exceptionMsg='" + exceptionMsg + '\'' +
                '}';
    }
}