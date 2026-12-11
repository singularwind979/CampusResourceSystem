package com.zhaoyuyang.crs.view.swing.table;

import com.zhaoyuyang.crs.entity.OperationLogRecord;

import java.time.format.DateTimeFormatter;

/**
 * Read-only table model for {@link OperationLogRecord} rows.
 */
public class OperationLogTableModel extends EntityTableModel<OperationLogRecord> {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public OperationLogTableModel() {
        super("Log ID", "Username", "Operate Time", "Method",
                "Operation", "Params", "Result", "Exception");
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        OperationLogRecord log = getRow(rowIndex);
        switch (columnIndex) {
            case 0:
                return log.getLogId();
            case 1:
                return log.getUsername();
            case 2:
                return log.getOperateTime() == null ? "" : log.getOperateTime().format(FMT);
            case 3:
                return log.getMethodFullName();
            case 4:
                return log.getOperationDesc();
            case 5:
                return log.getParams();
            case 6:
                return log.getResultInfo();
            case 7:
                return log.getExceptionMsg();
            default:
                return null;
        }
    }
}