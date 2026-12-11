package com.zhaoyuyang.crs.entity;

/**
 * Reservation state machine (single source of truth for status transitions).
 *
 * Legal transitions:
 *   PENDING -> PASS   (admin approve)
 *   PENDING -> REJECT (admin reject)
 *   PENDING -> CANCEL (student cancel before review)
 *   PASS    -> CANCEL (student cancel after approval)
 * REJECT and CANCEL are terminal states (no further transitions allowed).
 */
public enum ReserveStatus {
    /** The reservation is pending review by admin. */
    PENDING,
    /** The reservation has been approved. */
    PASS,
    /** The reservation has been rejected. */
    REJECT,
    /** The reservation has been canceled by the student. */
    CANCEL;

    /**
     * Checks whether this status can transition to the given target status.
     * Uses early-return switch for readability; {@code default} clause handles
     * terminal states (REJECT/CANCEL) and any unexpected values uniformly.
     *
     * @param target the target status to transition to
     * @return {@code true} if the transition is legal, {@code false} otherwise
     */
    public boolean canTransitionTo(ReserveStatus target) {
        switch (this) {
            case PENDING: return target == PASS || target == REJECT || target == CANCEL;
            case PASS:    return target == CANCEL;
            default:      return false;
        }
    }
}