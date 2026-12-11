package com.zhaoyuyang.crs.entity;

import java.time.LocalDateTime;

/**
 * ReserveRecord entity.
 * Represents a reservation submitted by a student for a campus resource.
 * Each record has a unique identifier, resource reference, applicant,
 * time range, status, and an optional remark.
 */
public class ReserveRecord {
    /**
     * Fields of the reservation record.
     */
    private int recordId;
    private int resourceId;
    private String applicantUsername;
    private LocalDateTime applyTime;
    private LocalDateTime reserveStartTime;
    private LocalDateTime reserveEndTime;
    private ReserveStatus status;
    private String remark;
    private String rejectReason;
    private LocalDateTime auditTime;

    /**
     * Default constructor with no parameters.
     */
    public ReserveRecord() {
    }

    /**
     * Constructor with parameters.
     *
     * @param recordId          the unique identifier of the reservation
     * @param resourceId        the identifier of the reserved resource
     * @param applicantUsername the username of the applicant
     * @param applyTime         the time when the reservation was submitted
     * @param reserveStartTime  the start time of the reservation
     * @param reserveEndTime    the end time of the reservation
     * @param status            the current status of the reservation
     * @param remark            an optional remark for the reservation
     */
    public ReserveRecord(int recordId, int resourceId, String applicantUsername,
                         LocalDateTime applyTime, LocalDateTime reserveStartTime,
                         LocalDateTime reserveEndTime, ReserveStatus status, String remark) {
        this.recordId = recordId;
        this.resourceId = resourceId;
        this.applicantUsername = applicantUsername;
        this.applyTime = applyTime;
        this.reserveStartTime = reserveStartTime;
        this.reserveEndTime = reserveEndTime;
        this.status = status;
        this.remark = remark;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public int getResourceId() {
        return resourceId;
    }

    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
    }

    public String getApplicantUsername() {
        return applicantUsername;
    }

    public void setApplicantUsername(String applicantUsername) {
        this.applicantUsername = applicantUsername;
    }

    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    public LocalDateTime getReserveStartTime() {
        return reserveStartTime;
    }

    public void setReserveStartTime(LocalDateTime reserveStartTime) {
        this.reserveStartTime = reserveStartTime;
    }

    public LocalDateTime getReserveEndTime() {
        return reserveEndTime;
    }

    public void setReserveEndTime(LocalDateTime reserveEndTime) {
        this.reserveEndTime = reserveEndTime;
    }

    public ReserveStatus getStatus() {
        return status;
    }

    public void setStatus(ReserveStatus status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public LocalDateTime getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(LocalDateTime auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * Returns a string representation of the reservation record, including
     * audit metadata (reject reason and audit time) when present.
     *
     * @return a string in the format: "ReserveRecord{recordId=..., resourceId=..., ...}"
     */
    @Override
    public String toString() {
        return "ReserveRecord{" +
                "recordId=" + recordId +
                ", resourceId=" + resourceId +
                ", applicantUsername='" + applicantUsername + '\'' +
                ", applyTime=" + applyTime +
                ", reserveStartTime=" + reserveStartTime +
                ", reserveEndTime=" + reserveEndTime +
                ", status=" + status +
                ", remark='" + remark + '\'' +
                ", rejectReason='" + (rejectReason != null ? rejectReason : "") + '\'' +
                ", auditTime=" + (auditTime != null ? auditTime : "null") +
                '}';
    }
}