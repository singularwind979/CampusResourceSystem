package com.zhaoyuyang.crs.entity;

/**
 * ReserveStatus Enum.
 * Represents the current status of a reservation record.
 */
public enum ReserveStatus {
    /** The reservation is pending review by admin. */
    PENDING,
    /** The reservation has been approved. */
    PASS,
    /** The reservation has been rejected. */
    REJECT,
    /** The reservation has been canceled by the student. */
    CANCEL
}