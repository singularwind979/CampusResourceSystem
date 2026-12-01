package com.zhaoyuyang.crs.entity;

import com.zhaoyuyang.crs.enums.ReserveStatus;

/**
 * StatusStatDTO - global count of reservations in one status.
 * Produced at query time by streaming aggregation on {@link ReserveRecord}
 * collections; it is a pure data-transfer object and is never persisted.
 */
public class StatusStatDTO {

    private ReserveStatus status;
    private long count;

    /**
     * Default constructor with no parameters.
     */
    public StatusStatDTO() {
    }

    /**
     * Constructor with all fields.
     *
     * @param status the reservation status
     * @param count  the number of reservations in this status (0 when absent)
     */
    public StatusStatDTO(ReserveStatus status, long count) {
        this.status = status;
        this.count = count;
    }

    /**
     * Returns the reservation status.
     *
     * @return the status
     */
    public ReserveStatus getStatus() {
        return status;
    }

    /**
     * Sets the reservation status.
     *
     * @param status the new status
     */
    public void setStatus(ReserveStatus status) {
        this.status = status;
    }

    /**
     * Returns the number of reservations in this status.
     *
     * @return the count
     */
    public long getCount() {
        return count;
    }

    /**
     * Sets the number of reservations in this status.
     *
     * @param count the new count
     */
    public void setCount(long count) {
        this.count = count;
    }

    /**
     * Returns a string representation of this statistics record.
     *
     * @return a formatted statistics summary
     */
    @Override
    public String toString() {
        return "StatusStatDTO{" +
                "status=" + status +
                ", count=" + count +
                '}';
    }
}
