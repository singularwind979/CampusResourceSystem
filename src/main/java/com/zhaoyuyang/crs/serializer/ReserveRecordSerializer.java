package com.zhaoyuyang.crs.serializer;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.enums.ReserveStatus;

import java.time.LocalDateTime;

/**
 * Static-inner-class singleton serializer for {@link ReserveRecord}.
 * Serializes reservation records to pipe-delimited strings (10 fields) and vice versa,
 * including audit metadata (reject reason, audit time).
 */
public class ReserveRecordSerializer implements Serializer<ReserveRecord> {

    private static class Holder {
        private static final ReserveRecordSerializer INSTANCE = new ReserveRecordSerializer();
    }

    /**
     * Returns the singleton instance of {@code ReserveRecordSerializer}.
     *
     * @return the singleton ReserveRecordSerializer
     */
    public static ReserveRecordSerializer getInstance() {
        return Holder.INSTANCE;
    }

    private ReserveRecordSerializer() {
    }

    /**
     * Serializes a {@link ReserveRecord} to a pipe-delimited string.
     * Fields (10 total): recordId|resourceId|applicantUserId|applyTime|reserveStartTime|reserveEndTime|status|remark|rejectReason|auditTime
     *
     * @param obj the reservation record to serialize
     * @return the pipe-delimited string representation
     */
    @Override
    public String serialize(ReserveRecord obj) {
        return obj.getRecordId() + "|"
                + obj.getResourceId() + "|"
                + obj.getApplicantUserId() + "|"
                + obj.getApplyTime() + "|"
                + obj.getReserveStartTime() + "|"
                + obj.getReserveEndTime() + "|"
                + obj.getStatus().name() + "|"
                + (obj.getRemark() != null ? obj.getRemark() : "") + "|"
                + (obj.getRejectReason() != null ? obj.getRejectReason() : "") + "|"
                + (obj.getAuditTime() != null ? obj.getAuditTime().toString() : "");
    }

    /**
     * Deserializes a pipe-delimited string into a {@link ReserveRecord}.
     * Uses -1 as the split limit so empty trailing fields are preserved.
     *
     * @param line the pipe-delimited string to parse (must contain 10 fields)
     * @return the reconstructed reservation record
     * @throws IllegalArgumentException if the line does not contain 10 fields or fields are malformed
     */
    @Override
    public ReserveRecord deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 10) {
            throw new IllegalArgumentException("Malformed reservation line: expected 10 fields, got " + parts.length);
        }
        int recordId = Integer.parseInt(parts[0]);
        int resourceId = Integer.parseInt(parts[1]);
        int applicantUserId = Integer.parseInt(parts[2]);
        LocalDateTime applyTime = LocalDateTime.parse(parts[3]);
        LocalDateTime reserveStartTime = LocalDateTime.parse(parts[4]);
        LocalDateTime reserveEndTime = LocalDateTime.parse(parts[5]);
        ReserveStatus status = ReserveStatus.valueOf(parts[6]);
        String remark = parts[7].isEmpty() ? null : parts[7];
        String rejectReason = parts[8].isEmpty() ? null : parts[8];
        LocalDateTime auditTime = parts[9].isEmpty() ? null : LocalDateTime.parse(parts[9]);

        ReserveRecord record = new ReserveRecord(recordId, resourceId, applicantUserId,
                applyTime, reserveStartTime, reserveEndTime, status, remark);
        record.setRejectReason(rejectReason);
        record.setAuditTime(auditTime);
        return record;
    }
}