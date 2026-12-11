package com.zhaoyuyang.crs.view.swing.table;

import com.zhaoyuyang.crs.entity.CampusResource;

/**
 * Read-only table model for {@link CampusResource} rows.
 */
public class ResourceTableModel extends EntityTableModel<CampusResource> {

    public ResourceTableModel() {
        super("ID", "Name", "Type", "Status", "Location", "Description");
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        CampusResource resource = getRow(rowIndex);
        switch (columnIndex) {
            case 0:
                return resource.getId();
            case 1:
                return resource.getName();
            case 2:
                return resource.getType();
            case 3:
                return resource.getStatus();
            case 4:
                return resource.getLocation();
            case 5:
                return resource.getDescription();
            default:
                return null;
        }
    }
}