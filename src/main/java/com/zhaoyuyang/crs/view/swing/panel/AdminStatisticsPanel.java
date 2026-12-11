package com.zhaoyuyang.crs.view.swing.panel;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.ReserveRecordController;
import com.zhaoyuyang.crs.dto.ResourceStatDTO;
import com.zhaoyuyang.crs.dto.StatusStatDTO;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.dto.UserStatDTO;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Admin statistics panel. Renders the four statistics reports provided by
 * {@link ReserveRecordController} into a single read-only table that is rebuilt
 * on every query.
 */
public class AdminStatisticsPanel extends JPanel {

    private final User admin;
    private final JTable table = new JTable();

    /**
     * @param admin the authenticated admin
     */
    public AdminStatisticsPanel(User admin) {
        this.admin = admin;
        setLayout(new BorderLayout());

        JButton resourceBtn = new JButton("Resource Stats");
        JButton hotBtn = new JButton("Hot Resources");
        JButton userBtn = new JButton("User Stats");
        JButton overviewBtn = new JButton("Status Overview");
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolBar.add(resourceBtn);
        toolBar.add(hotBtn);
        toolBar.add(userBtn);
        toolBar.add(overviewBtn);

        resourceBtn.addActionListener(e -> showResourceStats());
        hotBtn.addActionListener(e -> showHotResources());
        userBtn.addActionListener(e -> showUserStats());
        overviewBtn.addActionListener(e -> showStatusOverview());

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        showResourceStats();
    }

    private void showResourceStats() {
        Result<List<ResourceStatDTO>> result = ReserveRecordController.resourceStatistics(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        List<ResourceStatDTO> stats = result.getData();
        Object[][] data = new Object[stats.size()][7];
        for (int i = 0; i < stats.size(); i++) {
            ResourceStatDTO s = stats.get(i);
            data[i][0] = s.getResourceId();
            data[i][1] = s.getResourceName();
            data[i][2] = s.getTotalApplyCount();
            data[i][3] = s.getPassCount();
            data[i][4] = s.getRejectCount();
            data[i][5] = s.getCancelCount();
            data[i][6] = String.format("%.2f%%", s.getPassRate() * 100);
        }
        setStatsTable(new String[]{"Resource ID", "Name", "Total", "Pass",
                "Reject", "Cancel", "Pass Rate"}, data);
    }

    private void showHotResources() {
        String input = JOptionPane.showInputDialog(this,
                "Please enter the number of top resources to show (e.g. 10):");
        if (input == null) {
            return;
        }
        int topN;
        try {
            topN = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            showError("Invalid number.");
            return;
        }
        Result<List<ResourceStatDTO>> result = ReserveRecordController.hotResources(admin, topN);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        List<ResourceStatDTO> stats = result.getData();
        Object[][] data = new Object[stats.size()][7];
        for (int i = 0; i < stats.size(); i++) {
            ResourceStatDTO s = stats.get(i);
            data[i][0] = s.getResourceId();
            data[i][1] = s.getResourceName();
            data[i][2] = s.getTotalApplyCount();
            data[i][3] = s.getPassCount();
            data[i][4] = s.getRejectCount();
            data[i][5] = s.getCancelCount();
            data[i][6] = String.format("%.2f%%", s.getPassRate() * 100);
        }
        setStatsTable(new String[]{"Resource ID", "Name", "Total", "Pass",
                "Reject", "Cancel", "Pass Rate"}, data);
    }

    private void showUserStats() {
        Result<List<UserStatDTO>> result = ReserveRecordController.userStatistics(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        List<UserStatDTO> stats = result.getData();
        Object[][] data = new Object[stats.size()][6];
        for (int i = 0; i < stats.size(); i++) {
            UserStatDTO s = stats.get(i);
            data[i][0] = s.getUserId();
            data[i][1] = s.getUsername();
            data[i][2] = s.getTotalApplyCount();
            data[i][3] = s.getPassCount();
            data[i][4] = s.getRejectCount();
            data[i][5] = s.getCancelCount();
        }
        setStatsTable(new String[]{"User ID", "Username", "Total", "Pass", "Reject", "Cancel"}, data);
    }

    private void showStatusOverview() {
        Result<List<StatusStatDTO>> result = ReserveRecordController.statusOverview(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        List<StatusStatDTO> stats = result.getData();
        Object[][] data = new Object[stats.size()][2];
        for (int i = 0; i < stats.size(); i++) {
            StatusStatDTO s = stats.get(i);
            data[i][0] = s.getStatus();
            data[i][1] = s.getCount();
        }
        setStatsTable(new String[]{"Status", "Count"}, data);
    }

    private void setStatsTable(String[] columns, Object[][] data) {
        table.setModel(new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}