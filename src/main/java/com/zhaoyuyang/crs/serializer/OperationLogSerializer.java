package com.zhaoyuyang.crs.serializer;

import com.zhaoyuyang.crs.entity.OperationLogRecord;

import java.time.LocalDateTime;

/**
 * Static-inner-class singleton serializer for {@link OperationLogRecord}.
 * Serializes log records to pipe-delimited strings and vice versa.
 *
 * <p>Fields (8 total):
 * logId|username|operateTime|methodFullName|operationDesc|params|resultInfo|exceptionMsg</p>
 *
 * <p>All string fields are passed through {@link #escape(String)} so that
 * arbitrary content (exception stack traces containing newlines, pipes, etc.)
 * round-trips safely. {@code operateTime} is stored as empty string when null.</p>
 */
public class OperationLogSerializer implements Serializer<OperationLogRecord> {

    private static class Holder {
        private static final OperationLogSerializer INSTANCE = new OperationLogSerializer();
    }

    /**
     * Returns the singleton instance of {@code OperationLogSerializer}.
     *
     * @return the singleton OperationLogSerializer
     */
    public static OperationLogSerializer getInstance() {
        return Holder.INSTANCE;
    }

    private OperationLogSerializer() {
    }

    /**
     * Serializes an {@link OperationLogRecord} to a pipe-delimited string.
     *
     * @param obj the log record to serialize
     * @return the pipe-delimited string representation
     */
    @Override
    public String serialize(OperationLogRecord obj) {
        return escape(String.valueOf(obj.getLogId())) + "|"
                + escape(obj.getUsername()) + "|"
                + escape(obj.getOperateTime() != null ? obj.getOperateTime().toString() : "") + "|"
                + escape(obj.getMethodFullName()) + "|"
                + escape(obj.getOperationDesc()) + "|"
                + escape(obj.getParams()) + "|"
                + escape(obj.getResultInfo()) + "|"
                + escape(obj.getExceptionMsg());
    }

    /**
     * Deserializes a pipe-delimited string into an {@link OperationLogRecord}.
     *
     * @param line the pipe-delimited string to parse (must contain 8 fields)
     * @return the reconstructed log record
     * @throws IllegalArgumentException if the line does not contain 8 fields or fields are malformed
     */
    @Override
    public OperationLogRecord deserialize(String line) {
        String[] parts = splitEscaped(line);
        if (parts.length < 8) {
            throw new IllegalArgumentException(
                    "Malformed operation log line: expected 8 fields, got " + parts.length);
        }
        int logId = Integer.parseInt(unescape(parts[0]));
        String username = unescape(parts[1]);
        LocalDateTime operateTime = parts[2].isEmpty()
                ? null : LocalDateTime.parse(unescape(parts[2]));
        String methodFullName = unescape(parts[3]);
        String operationDesc = unescape(parts[4]);
        String params = unescape(parts[5]);
        String resultInfo = unescape(parts[6]);
        String exceptionMsg = unescape(parts[7]);

        return new OperationLogRecord(logId, username, operateTime, methodFullName,
                operationDesc, params, resultInfo, exceptionMsg);
    }
}