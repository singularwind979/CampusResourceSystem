package com.zhaoyuyang.crs.entity;

import com.zhaoyuyang.crs.enums.ReserveStatus;

import java.time.LocalDateTime;

/**
 * ReserveRecord entity.
 * Represents a reservation submitted by a student for a campus resource.
 * Each record has a unique identifier, resource reference, applicant,
 * time range, status, and an optional remark.
 */
public class ReserveRecord {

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

    /**
     * Returns the unique identifier of this reservation record.
     *
     * @return the record id
     */
    public int getRecordId() {
        return recordId;
    }

    /**
     * Sets the unique identifier of this reservation record.
     *
     * @param recordId the new record id
     */
    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    /**
     * Returns the id of the resource being reserved.
     *
     * @return the resource id
     */
    public int getResourceId() {
        return resourceId;
    }

    /**
     * Sets the id of the resource being reserved.
     *
     * @param resourceId the new resource id
     */
    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * Returns the username of the applicant.
     *
     * @return the applicant username
     */
    public String getApplicantUsername() {
        return applicantUsername;
    }

    /**
     * Sets the username of the applicant.
     *
     * @param applicantUsername the new applicant username
     */
    public void setApplicantUsername(String applicantUsername) {
        this.applicantUsername = applicantUsername;
    }

    /**
     * Returns the time when this reservation was submitted.
     *
     * @return the apply time
     */
    public LocalDateTime getApplyTime() {
        return applyTime;
    }

    /**
     * Sets the time when this reservation was submitted.
     *
     * @param applyTime the new apply time
     */
    public void setApplyTime(LocalDateTime applyTime) {
        this.applyTime = applyTime;
    }

    /**
     * Returns the start time of the reservation period.
     *
     * @return the reserve start time
     */
    public LocalDateTime getReserveStartTime() {
        return reserveStartTime;
    }

    /**
     * Sets the start time of the reservation period.
     *
     * @param reserveStartTime the new reserve start time
     */
    public void setReserveStartTime(LocalDateTime reserveStartTime) {
        this.reserveStartTime = reserveStartTime;
    }

    /**
     * Returns the end time of the reservation period.
     *
     * @return the reserve end time
     */
    public LocalDateTime getReserveEndTime() {
        return reserveEndTime;
    }

    /**
     * Sets the end time of the reservation period.
     *
     * @param reserveEndTime the new reserve end time
     */
    public void setReserveEndTime(LocalDateTime reserveEndTime) {
        this.reserveEndTime = reserveEndTime;
    }

    /**
     * Returns the current status of this reservation.
     *
     * @return the reservation status
     */
    public ReserveStatus getStatus() {
        return status;
    }

    /**
     * Sets the current status of this reservation.
     *
     * @param status the new reservation status
     */
    public void setStatus(ReserveStatus status) {
        this.status = status;
    }

    /**
     * Returns the optional remark attached to this reservation.
     *
     * @return the remark, or {@code null} if absent
     */
    public String getRemark() {
        return remark;
    }

    /**
     * Sets the remark attached to this reservation.
     *
     * @param remark the new remark
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * Returns the reject reason, populated only when the status is {@link ReserveStatus#REJECT}.
     *
     * @return the reject reason, or {@code null} if not rejected
     */
    public String getRejectReason() {
        return rejectReason;
    }

    /**
     * Sets the reject reason.
     *
     * @param rejectReason the new reject reason
     */
    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    /**
     * Returns the audit time, populated when an admin approves or rejects this reservation.
     *
     * @return the audit time, or {@code null} if not yet audited
     */
    public LocalDateTime getAuditTime() {
        return auditTime;
    }

    /**
     * Sets the audit time.
     *
     * @param auditTime the new audit time
     */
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