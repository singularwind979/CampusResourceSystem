package com.zhaoyuyang.crs.view.swing.panel;

import com.zhaoyuyang.crs.common.Result;
import com.zhaoyuyang.crs.controller.ResourceController;
import com.zhaoyuyang.crs.entity.CampusResource;
import com.zhaoyuyang.crs.entity.User;
import com.zhaoyuyang.crs.enums.ResourceStatus;
import com.zhaoyuyang.crs.enums.ResourceType;
import com.zhaoyuyang.crs.view.swing.table.ResourceTableModel;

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
 * Admin resource management panel: lists all resources in a table and supports
 * add, edit and delete via pop-up forms. All operations delegate to
 * {@link ResourceController}.
 */
public class AdminResourcePanel extends JPanel {

    private final User admin;
    private final ResourceTableModel model = new ResourceTableModel();
    private final JTable table = new JTable(model);

    /**
     * @param admin the authenticated admin
     */
    public AdminResourcePanel(User admin) {
        this.admin = admin;
        setLayout(new BorderLayout());

        JButton refreshBtn = new JButton("Refresh");
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolBar.add(refreshBtn);
        toolBar.add(addBtn);
        toolBar.add(editBtn);
        toolBar.add(deleteBtn);

        refreshBtn.addActionListener(e -> refresh());
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());

        add(toolBar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        Result<List<CampusResource>> result = ResourceController.getAll(admin);
        if (result.isFail()) {
            showError(result.getMessage());
            return;
        }
        model.setRows(result.getData());
    }

    private void onAdd() {
        CampusResource resource = showResourceForm(null, "Add Resource", false);
        if (resource == null) {
            return;
        }
        resource.setStatus(ResourceStatus.AVAILABLE);
        Result<Void> result = ResourceController.add(admin, resource);
        showResult(result);
        if (result.isSuccess()) {
            refresh();
        }
    }

    private void onEdit() {
        CampusResource selected = selectedResource();
        if (selected == null) {
            return;
        }
        CampusResource updated = showResourceForm(selected, "Update Resource", true);
        if (updated == null) {
            return;
        }
        Result<Void> result = ResourceController.update(admin, updated);
        showResult(result);
        if (result.isSuccess()) {
            refresh();
        }
    }

    private void onDelete() {
        CampusResource selected = selectedResource();
        if (selected == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete resource id=" + selected.getId() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        Result<Void> result = ResourceController.delete(admin, selected.getId());
        showResult(result);
        if (result.isSuccess()) {
            refresh();
        }
    }

    private CampusResource selectedResource() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a resource first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return model.getRow(row);
    }

    private CampusResource showResourceForm(CampusResource prefill, String title, boolean editableStatus) {
        JTextField name = new JTextField(prefill != null ? prefill.getName() : "", 15);
        JComboBox<ResourceType> type = new JComboBox<>(ResourceType.values());
        if (prefill != null && prefill.getType() != null) {
            type.setSelectedItem(prefill.getType());
        }
        JComboBox<ResourceStatus> status = new JComboBox<>(ResourceStatus.values());
        if (prefill != null && prefill.getStatus() != null) {
            status.setSelectedItem(prefill.getStatus());
        }
        status.setEnabled(editableStatus);
        JTextField location = new JTextField(prefill != null ? prefill.getLocation() : "", 15);
        JTextField description = new JTextField(prefill != null ? prefill.getDescription() : "", 15);

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(new JLabel("Type:"));
        form.add(type);
        form.add(new JLabel("Status:"));
        form.add(status);
        form.add(new JLabel("Location:"));
        form.add(location);
        form.add(new JLabel("Description:"));
        form.add(description);

        int option = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return null;
        }
        CampusResource resource = prefill != null ? prefill : new CampusResource();
        resource.setName(name.getText().trim());
        resource.setType((ResourceType) type.getSelectedItem());
        resource.setStatus((ResourceStatus) status.getSelectedItem());
        resource.setLocation(location.getText().trim());
        resource.setDescription(description.getText().trim());
        return resource;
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