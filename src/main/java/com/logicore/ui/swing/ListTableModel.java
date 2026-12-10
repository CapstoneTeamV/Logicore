package com.logicore.ui.swing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

/**
 * Πίνακας (JTable) πάνω σε μια λίστα αντικειμένων του μοντέλου.
 * Κάθε γραμμή είναι ένα αντικείμενο και οι στήλες βγαίνουν από τη συνάρτηση {@code toRow}.
 *
 * @param <T> το είδος των γραμμών, π.χ. Customer
 */
public class ListTableModel<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] columns;
    private final transient Function<T, Object[]> toRow;
    private final transient List<T> rows = new ArrayList<>();

    public ListTableModel(String[] columns, Function<T, Object[]> toRow) {
        this.columns = columns.clone();
        this.toRow = toRow;
    }

    /** Αντικαθιστά όλες τις γραμμές. */
    public void setRows(List<? extends T> list) {
        rows.clear();
        rows.addAll(list);
        fireTableDataChanged();
    }

    /** Το αντικείμενο μιας γραμμής, ή null αν δεν υπάρχει. */
    public T getRow(int index) {
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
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
    public Object getValueAt(int row, int column) {
        return toRow.apply(rows.get(row))[column];
    }
}
