package com.zhaoyuyang.crs.view.swing.table;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic read-only table model that wraps a list of domain entities.
 * Subclasses supply the column headers and per-cell value extraction through
 * {@link #getValueAt(int, int)}; rows are replaced wholesale via
 * {@link #setRows(List)} and the backing entity of a row is retrieved via
 * {@link #getRow(int)} so callers can act on the selection.
 *
 * @param <T> the entity type displayed in each row
 */
public abstract class EntityTableModel<T> extends AbstractTableModel {

    private final String[] columns;
    private List<T> rows = new ArrayList<>();

    /**
     * Creates a model with the given column headers in display order.
     *
     * @param columns the column names
     */
    protected EntityTableModel(String... columns) {
        this.columns = columns;
    }

    /**
     * Replaces all displayed rows and notifies the table to repaint.
     *
     * @param rows the new row data
     */
    public void setRows(List<T> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    /**
     * Returns the entity backing the given row index.
     *
     * @param index the row index
     * @return the entity at that row
     */
    public T getRow(int index) {
        return rows.get(index);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}