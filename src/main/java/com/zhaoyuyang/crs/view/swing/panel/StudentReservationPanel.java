package com.zhaoyuyang.crs.view.swing.panel;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.ReserveRecordController;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.view.swing.table.ReserveRecordTableModel;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Student reservation panel: lists the student's own reservations and supports
 * cancelling the selected one. All operations delegate to
 * {@link ReserveRecordController}.
 */
public class StudentReservationPanel extends JPanel {

    private final User student;
    private final ReserveRecordTableModel model = new ReserveRecordTableModel();
    private final JTable table = new JTable(model);

    /**
     * @param student the authenticated student
     */
    public StudentReservationPanel(User student) {
        this.student = student;
        setLayout(new BorderLayout());

        JButton refreshBtn = new JButton("Refresh");
        JButton cancelBtn = new JButton("Cancel Reservation");
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolBar.add(refreshBtn);
        toolBar.add(cancelBtn);

        refreshBtn.addActionListener(e -> refresh());
        cancelBtn.addActionListener(e -> onCancel());

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        Result<List<ReserveRecord>> result = ReserveRecordController.getMy(student);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void onCancel() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ReserveRecord selected = model.getRow(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel reservation record id=" + selected.getRecordId() + "?",
                "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        Result<Void> result = ReserveRecordController.cancel(student, selected.getRecordId());
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Success" : "Error",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        if (result.isSuccess()) {
            refresh();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}