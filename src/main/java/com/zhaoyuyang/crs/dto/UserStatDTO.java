package com.zhaoyuyang.crs.dto;

/**
 * UserStatDTO - aggregated reservation statistics for one applicant.
 * Produced at query time by streaming aggregation on {@link ReserveRecord}
 * collections; it is a pure data-transfer object and is never persisted.
 */
public class UserStatDTO {

    private int userId;
    private String username;
    private long totalApplyCount;
    private long passCount;
    private long rejectCount;
    private long cancelCount;

    /**
     * Default constructor with no parameters.
     */
    public UserStatDTO() {
    }

    /**
     * Constructor with all fields.
     *
     * @param userId          the applicant user id (primary key)
     * @param username        the applicant username, or "? if the user no longer exists
     * @param totalApplyCount total reservations submitted by this applicant
     * @param passCount       number of approved reservations
     * @param rejectCount     number of rejected reservations
     * @param cancelCount     number of canceled reservations
     */
    public UserStatDTO(int userId, String username, long totalApplyCount,
                       long passCount, long rejectCount, long cancelCount) {
        this.userId = userId;
        this.username = username;
        this.totalApplyCount = totalApplyCount;
        this.passCount = passCount;
        this.rejectCount = rejectCount;
        this.cancelCount = cancelCount;
    }

    /**
     * Returns the applicant user id.
     *
     * @return the user id
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Sets the applicant user id.
     *
     * @param userId the new user id
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Returns the applicant username.
     *
     * @return the username, or "[DELETED_USER]" if the user was deleted
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the applicant username.
     *
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the total number of reservations submitted.
     *
     * @return total apply count
     */
    public long getTotalApplyCount() {
        return totalApplyCount;
    }

    /**
     * Sets the total number of reservations submitted.
     *
     * @param totalApplyCount the new total apply count
     */
    public void setTotalApplyCount(long totalApplyCount) {
        this.totalApplyCount = totalApplyCount;
    }

    /**
     * Returns the number of approved reservations.
     *
     * @return pass count
     */
    public long getPassCount() {
        return passCount;
    }

    /**
     * Sets the number of approved reservations.
     *
     * @param passCount the new pass count
     */
    public void setPassCount(long passCount) {
        this.passCount = passCount;
    }

    /**
     * Returns the number of rejected reservations.
     *
     * @return reject count
     */
    public long getRejectCount() {
        return rejectCount;
    }

    /**
     * Sets the number of rejected reservations.
     *
     * @param rejectCount the new reject count
     */
    public void setRejectCount(long rejectCount) {
        this.rejectCount = rejectCount;
    }

    /**
     * Returns the number of canceled reservations.
     *
     * @return cancel count
     */
    public long getCancelCount() {
        return cancelCount;
    }

    /**
     * Sets the number of canceled reservations.
     *
     * @param cancelCount the new cancel count
     */
    public void setCancelCount(long cancelCount) {
        this.cancelCount = cancelCount;
    }

    /**
     * Returns a string representation of this statistics record.
     *
     * @return a formatted statistics summary
     */
    @Override
    public String toString() {
        return "UserStatDTO{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", totalApplyCount=" + totalApplyCount +
                ", passCount=" + passCount +
                ", rejectCount=" + rejectCount +
                ", cancelCount=" + cancelCount +
                '}';
    }
}
