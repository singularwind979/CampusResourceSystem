package com.zhaoyuyang.crs.view.swing.panel;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.OperationLogController;
import com.zhaoyuyang.crs.entity.OperationLogRecord;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.view.swing.table.OperationLogTableModel;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Admin operation log panel: lists all logs or filters by username. All
 * queries delegate to {@link OperationLogController}.
 */
public class AdminLogPanel extends JPanel {

    private final User admin;
    private final OperationLogTableModel model = new OperationLogTableModel();
    private final JTable table = new JTable(model);

    /**
     * @param admin the authenticated admin
     */
    public AdminLogPanel(User admin) {
        this.admin = admin;
        setLayout(new BorderLayout());

        JButton refreshBtn = new JButton("Refresh");
        JButton searchBtn = new JButton("Search By Username");
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolBar.add(refreshBtn);
        toolBar.add(searchBtn);

        refreshBtn.addActionListener(e -> refresh());
        searchBtn.addActionListener(e -> onSearch());

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        Result<List<OperationLogRecord>> result = OperationLogController.getAll(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void onSearch() {
        String username = JOptionPane.showInputDialog(this,
                "Please enter the username to search:");
        if (username == null) {
            return;
        }
        Result<List<OperationLogRecord>> result =
                OperationLogController.getByUsername(admin, username.trim());
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}