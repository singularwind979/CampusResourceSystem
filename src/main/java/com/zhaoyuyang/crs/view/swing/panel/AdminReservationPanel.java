package com.zhaoyuyang.crs.view.swing.panel;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.ReserveRecordController;
import com.zhaoyuyang.crs.entity.ReserveRecord;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ReserveStatus;
import com.zhaoyuyang.crs.view.swing.table.ReserveRecordTableModel;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Admin reservation review panel: lists all or pending reservations, supports
 * approve / reject with a reason, and multi-criteria search. All operations
 * delegate to {@link ReserveRecordController}.
 */
public class AdminReservationPanel extends JPanel {

    private final User admin;
    private final ReserveRecordTableModel model = new ReserveRecordTableModel();
    private final JTable table = new JTable(model);

    /**
     * @param admin the authenticated admin
     */
    public AdminReservationPanel(User admin) {
        this.admin = admin;
        setLayout(new BorderLayout());

        JButton allBtn = new JButton("Refresh All");
        JButton pendingBtn = new JButton("Pending Only");
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");
        JButton searchBtn = new JButton("Search");
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolBar.add(allBtn);
        toolBar.add(pendingBtn);
        toolBar.add(approveBtn);
        toolBar.add(rejectBtn);
        toolBar.add(searchBtn);

        allBtn.addActionListener(e -> refreshAll());
        pendingBtn.addActionListener(e -> refreshPending());
        approveBtn.addActionListener(e -> onApprove());
        rejectBtn.addActionListener(e -> onReject());
        searchBtn.addActionListener(e -> onSearch());

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refreshAll();
    }

    private void refreshAll() {
        Result<List<ReserveRecord>> result = ReserveRecordController.getAll(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void refreshPending() {
        Result<List<ReserveRecord>> result = ReserveRecordController.getPending(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void onApprove() {
        ReserveRecord selected = selectedRecord();
        if (selected == null) {
            return;
        }
        Result<Void> result = ReserveRecordController.approve(admin, selected.getRecordId());
        showResult(result);
        if (result.isSuccess()) {
            refreshAll();
        }
    }

    private void onReject() {
        ReserveRecord selected = selectedRecord();
        if (selected == null) {
            return;
        }
        String reason = JOptionPane.showInputDialog(this, "Please enter the reject reason:");
        if (reason == null) {
            return;
        }
        Result<Void> result = ReserveRecordController.reject(admin, selected.getRecordId(), reason);
        showResult(result);
        if (result.isSuccess()) {
            refreshAll();
        }
    }

    private void onSearch() {
        JTextField resourceIdField = new JTextField(10);
        JTextField applicantField = new JTextField(10);
        JComboBox<String> statusBox = new JComboBox<>(
                new String[]{"ALL", "PENDING", "PASS", "REJECT", "CANCEL"});

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Resource ID (empty to skip):"));
        form.add(resourceIdField);
        form.add(new JLabel("Applicant (empty to skip):"));
        form.add(applicantField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        int option = JOptionPane.showConfirmDialog(this, form, "Search Reservations",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        Integer resourceId = null;
        String resourceIdText = resourceIdField.getText().trim();
        if (!resourceIdText.isEmpty()) {
            try {
                resourceId = Integer.parseInt(resourceIdText);
            } catch (NumberFormatException e) {
                showError("Invalid resource id.");
                return;
            }
        }
        String applicant = applicantField.getText().trim();
        if (applicant.isEmpty()) {
            applicant = null;
        }
        ReserveStatus status = "ALL".equals(statusBox.getSelectedItem())
                ? null
                : ReserveStatus.valueOf((String) statusBox.getSelectedItem());

        Result<List<ReserveRecord>> result = ReserveRecordController.search(resourceId, applicant, status);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private ReserveRecord selectedRecord() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a reservation first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return model.getRow(row);
    }

    private void showResult(Result<?> result) {
        JOptionPane.showMessageDialog(this, result.getMessage(),
                result.isSuccess() ? "Success" : "Error",
                result.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}