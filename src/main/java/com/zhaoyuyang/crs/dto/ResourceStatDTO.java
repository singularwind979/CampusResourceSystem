package com.zhaoyuyang.crs.dto;

/**
 * ResourceStatDTO - aggregated reservation statistics for one resource.
 * Produced at query time by streaming aggregation on {@link ReserveRecord}
 * collections; it is a pure data-transfer object and is never persisted.
 */
public class ResourceStatDTO {

    private int resourceId;
    private String resourceName;
    private long totalApplyCount;
    private long passCount;
    private long rejectCount;
    private long cancelCount;
    private double passRate;

    /**
     * Default constructor with no parameters.
     */
    public ResourceStatDTO() {
    }

    /**
     * Constructor with all fields.
     *
     * @param resourceId      the resource id
     * @param resourceName    the resource name, or "[DELETED_RESOURCE]" if the resource no longer exists
     * @param totalApplyCount total reservation applications for this resource
     * @param passCount       number of approved reservations
     * @param rejectCount     number of rejected reservations
     * @param cancelCount     number of canceled reservations
     * @param passRate        approval rate in [0, 1]; 0 when totalApplyCount is 0
     */
    public ResourceStatDTO(int resourceId, String resourceName, long totalApplyCount,
                           long passCount, long rejectCount, long cancelCount, double passRate) {
        this.resourceId = resourceId;
        this.resourceName = resourceName;
        this.totalApplyCount = totalApplyCount;
        this.passCount = passCount;
        this.rejectCount = rejectCount;
        this.cancelCount = cancelCount;
        this.passRate = passRate;
    }

    /**
     * Returns the resource id.
     *
     * @return the resource id
     */
    public int getResourceId() {
        return resourceId;
    }

    /**
     * Sets the resource id.
     *
     * @param resourceId the new resource id
     */
    public void setResourceId(int resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * Returns the resource name.
     *
     * @return the resource name, or "[DELETED_RESOURCE]" if the resource was deleted
     */
    public String getResourceName() {
        return resourceName;
    }

    /**
     * Sets the resource name.
     *
     * @param resourceName the new resource name
     */
    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    /**
     * Returns the total number of reservation applications.
     *
     * @return total apply count
     */
    public long getTotalApplyCount() {
        return totalApplyCount;
    }

    /**
     * Sets the total number of reservation applications.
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
     * Returns the approval rate: passCount / totalApplyCount.
     *
     * @return the approval rate in [0, 1]; 0 when totalApplyCount is 0
     */
    public double getPassRate() {
        return passRate;
    }

    /**
     * Sets the approval rate.
     *
     * @param passRate the new approval rate
     */
    public void setPassRate(double passRate) {
        this.passRate = passRate;
    }

    /**
     * Returns a string representation of this statistics record.
     *
     * @return a formatted statistics summary
     */
    @Override
    public String toString() {
        return "ResourceStatDTO{" +
                "resourceId=" + resourceId +
                ", resourceName='" + resourceName + '\'' +
                ", totalApplyCount=" + totalApplyCount +
                ", passCount=" + passCount +
                ", rejectCount=" + rejectCount +
                ", cancelCount=" + cancelCount +
                ", passRate=" + String.format("%.2f%%", passRate * 100) +
                '}';
    }
}
