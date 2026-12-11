package com.zhaoyuyang.crs.util;

import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.ReserveStatus;

import java.time.LocalDateTime;

/**
 * ReserveRecordSerializer enum singleton for serializing and deserializing
 * ReserveRecord objects to and from pipe-delimited strings.
 */
public enum ReserveRecordSerializer implements Serializer<ReserveRecord> {
    /** The singleton instance of the ReserveRecordSerializer. */
    INSTANCE;

    /**
     * Serialize the ReserveRecord object to a string format.
     *
     * @param obj the object to serialize
     * @return the serialized string representation of the object
     */
    @Override
    public String serialize(ReserveRecord obj) {
        return obj.getRecordId() + "|"
                + obj.getResourceId() + "|"
                + obj.getApplicantUsername() + "|"
                + obj.getApplyTime() + "|"
                + obj.getReserveStartTime() + "|"
                + obj.getReserveEndTime() + "|"
                + obj.getStatus().name() + "|"
                + (obj.getRemark() != null ? obj.getRemark() : "") + "|"
                + (obj.getRejectReason() != null ? obj.getRejectReason() : "") + "|"
                + (obj.getAuditTime() != null ? obj.getAuditTime().toString() : "");
    }

    /**
     * Deserialize the string representation of the ReserveRecord object.
     * Uses {@code split("\\|", -1)} to preserve trailing empty fields so that
     * null-valued audit metadata does not cause field misalignment.
     *
     * @param line the serialized string representation of the object
     * @return the deserialized ReserveRecord object
     */
    @Override
    public ReserveRecord deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 10) {
            throw new IllegalArgumentException("Malformed reservation line: expected 10 fields, got " + parts.length);
        }
        int recordId = Integer.parseInt(parts[0]);
        int resourceId = Integer.parseInt(parts[1]);
        String applicantUsername = parts[2];
        LocalDateTime applyTime = LocalDateTime.parse(parts[3]);
        LocalDateTime reserveStartTime = LocalDateTime.parse(parts[4]);
        LocalDateTime reserveEndTime = LocalDateTime.parse(parts[5]);
        ReserveStatus status = ReserveStatus.valueOf(parts[6]);
        String remark = parts[7].isEmpty() ? null : parts[7];
        String rejectReason = parts[8].isEmpty() ? null : parts[8];
        LocalDateTime auditTime = parts[9].isEmpty() ? null : LocalDateTime.parse(parts[9]);

        ReserveRecord record = new ReserveRecord(recordId, resourceId, applicantUsername,
                applyTime, reserveStartTime, reserveEndTime, status, remark);
        record.setRejectReason(rejectReason);
        record.setAuditTime(auditTime);
        return record;
    }
}