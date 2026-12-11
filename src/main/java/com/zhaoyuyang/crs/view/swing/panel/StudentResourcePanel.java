package com.zhaoyuyang.crs.view.swing.panel;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.ReserveRecordController;
import com.zhaoyuyang.crs.controller.ResourceController;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.view.swing.table.ResourceTableModel;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Student resource browser: lists all available resources and lets the student
 * submit a reservation via a pop-up form. Resource browsing calls
 * {@link ResourceController}; reservation submission calls
 * {@link ReserveRecordController}.
 */
public class StudentResourcePanel extends JPanel {

    private final User student;
    private final ResourceTableModel model = new ResourceTableModel();
    private final JTable table = new JTable(model);

    /**
     * @param student the authenticated student
     */
    public StudentResourcePanel(User student) {
        this.student = student;
        setLayout(new BorderLayout());

        JButton refreshBtn = new JButton("Refresh");
        JButton submitBtn = new JButton("Submit Reservation");
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolBar.add(refreshBtn);
        toolBar.add(submitBtn);

        refreshBtn.addActionListener(e -> refresh());
        submitBtn.addActionListener(e -> onSubmit());

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        Result<List<CampusResource>> result = ResourceController.getAllAvailable();
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void onSubmit() {
        CampusResource selected = null;
        int row = table.getSelectedRow();
        if (row >= 0) {
            selected = model.getRow(row);
        }
        JTextField resourceIdField = new JTextField(
                selected != null ? String.valueOf(selected.getId()) : "", 10);
        JSpinner startSpinner = new JSpinner(new SpinnerDateModel());
        startSpinner.setEditor(new JSpinner.DateEditor(startSpinner, "yyyy-MM-dd HH:mm"));
        JSpinner endSpinner = new JSpinner(new SpinnerDateModel());
        endSpinner.setEditor(new JSpinner.DateEditor(endSpinner, "yyyy-MM-dd HH:mm"));
        JTextField remarkField = new JTextField(15);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Resource ID:"));
        form.add(resourceIdField);
        form.add(new JLabel("Start Time:"));
        form.add(startSpinner);
        form.add(new JLabel("End Time:"));
        form.add(endSpinner);
        form.add(new JLabel("Remark:"));
        form.add(remarkField);

        int option = JOptionPane.showConfirmDialog(this, form, "Submit Reservation",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        int resourceId;
        try {
            resourceId = Integer.parseInt(resourceIdField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Invalid resource id.");
            return;
        }
        LocalDateTime start = toLocalDateTime((Date) startSpinner.getValue());
        LocalDateTime end = toLocalDateTime((Date) endSpinner.getValue());
        Result<Void> result = ReserveRecordController.submit(
                student, resourceId, start, end, remarkField.getText().trim());
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Success" : "Error",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}