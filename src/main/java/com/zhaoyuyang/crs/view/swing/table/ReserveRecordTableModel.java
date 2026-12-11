package com.zhaoyuyang.crs.view.swing.table;

import com.zhaoyuyang.crs.entity.ReserveRecord;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Read-only table model for {@link ReserveRecord} rows. Time fields are
 * formatted to {@code yyyy-MM-dd HH:mm}; null audit fields render empty.
 */
public class ReserveRecordTableModel extends EntityTableModel<ReserveRecord> {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ReserveRecordTableModel() {
        super("Record ID", "Resource ID", "Applicant", "Apply Time",
                "Start", "End", "Status", "Remark", "Reject Reason", "Audit Time");
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ReserveRecord record = getRow(rowIndex);
        switch (columnIndex) {
            case 0:
                return record.getRecordId();
            case 1:
                return record.getResourceId();
            case 2:
                return record.getApplicantUserId();
            case 3:
                return format(record.getApplyTime());
            case 4:
                return format(record.getReserveStartTime());
            case 5:
                return format(record.getReserveEndTime());
            case 6:
                return record.getStatus();
            case 7:
                return record.getRemark();
            case 8:
                return record.getRejectReason() == null ? "" : record.getRejectReason();
            case 9:
                return format(record.getAuditTime());
            default:
                return null;
        }
    }

    private static String format(LocalDateTime time) {
        return time == null ? "" : time.format(FMT);
    }
}