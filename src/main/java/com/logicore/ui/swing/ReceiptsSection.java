package com.logicore.ui.swing;

import com.logicore.model.Customer;
import com.logicore.model.Pallet;
import com.logicore.model.PalletType;
import com.logicore.model.Receipt;
import com.logicore.model.ReceiptStatus;
import com.logicore.model.User;
import com.logicore.service.BusinessRuleException;
import com.logicore.service.PalletSpec;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Οθόνη Παραλαβές: αναγγελία και ακύρωση από τον Υπάλληλο, παραλαβή παλετών από τον Αποθηκάριο (Τ17, Τ18).
 */
public class ReceiptsSection extends Section {

    private static final long serialVersionUID = 1L;

    private final ListTableModel<Receipt> receipts = new ListTableModel<>(
            new String[] {"Κωδικός", "Πελάτης", "Κατάσταση", "Αναμενόμενες", "Παλέτες", "Αναγγελία", "Παραλαβή"},
            r -> new Object[] {r.getReceiptCode(), r.getCustomer().toString(), r.getStatus().getLabel(),
                r.getExpectedPallets(), r.getPallets().size(), r.getAnnouncedAt().format(Gui.DATE_TIME),
                r.getReceivedAt() == null ? "-" : r.getReceivedAt().format(Gui.DATE_TIME)});
    private final JTable table = new JTable(receipts);

    public ReceiptsSection(Services services, User user) {
        super(services, user, "Παραλαβές");
        add(Gui.table(table), BorderLayout.CENTER);
        actions(
                button("Αναγγελία παραλαβής", this::announce, User.Role.CLERK),
                button("Παραλαβή παλετών", this::receive, User.Role.WAREHOUSE),
                button("Ακύρωση αναγγελίας", this::cancel, User.Role.CLERK));
    }

    @Override
    public void refresh() {
        receipts.setRows(services.store().getReceipts());
    }

    public void select(int row) {
        table.setRowSelectionInterval(row, row);
    }

    private Receipt selectedAnnounced() {
        Receipt r = receipts.getRow(table.getSelectedRow());
        if (r == null || r.getStatus() != ReceiptStatus.ANNOUNCED) {
            throw new BusinessRuleException("Επιλέξτε παραλαβή σε κατάσταση «Αναγγέλθηκε»");
        }
        return r;
    }

    private void announce() {
        AnnounceForm form = new AnnounceForm(services.store().getCustomers());
        if (Gui.ask(this, "Αναγγελία παραλαβής", form)) {
            Receipt r = services.receipts().announce(user, (Customer) form.customer.getSelectedItem(),
                    (Integer) form.expected.getValue());
            Gui.info(this, "Καταχωρίστηκε η αναγγελία " + r.getReceiptCode());
        }
    }

    private void cancel() {
        Receipt r = selectedAnnounced();
        if (Gui.confirm(this, "Ακύρωση αναγγελίας", "Να ακυρωθεί η αναγγελία " + r.getReceiptCode() + " του πελάτη "
                + r.getCustomer() + ";")) {
            services.receipts().cancel(user, r);
        }
    }

    private void receive() {
        Receipt r = selectedAnnounced();
        ReceiveForm form = new ReceiveForm(r);
        if (Gui.ask(this, "Παραλαβή παλετών " + r.getReceiptCode(), form)) {
            List<Pallet> created = services.receipts().receive(user, r, form.specs());
            StringBuilder msg = new StringBuilder("Παραλήφθηκαν " + created.size() + " παλέτες:\n");
            for (Pallet p : created) {
                msg.append(p.getPalletCode()).append(": θέση ").append(p.getPosition().getCode()).append('\n');
            }
            Gui.info(this, msg.toString());
        }
    }

    /** Φόρμα αναγγελίας: πελάτης και πόσες παλέτες θα φέρει. */
    public static class AnnounceForm extends JPanel {
        private static final long serialVersionUID = 1L;
        final JComboBox<Customer> customer;
        final JSpinner expected = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

        public AnnounceForm(List<Customer> customers) {
            super(new BorderLayout());
            setOpaque(false);
            customer = new JComboBox<>(customers.toArray(new Customer[0]));
            add(Gui.form("Πελάτης:", customer, "Αναμενόμενες παλέτες:", expected));
        }
    }

    /**
     * Φόρμα παραλαβής: μία γραμμή ανά παλέτα που ήρθε, με τύπο και σημαίες (Τ8, Τ10).
     * Ο κωδικός και η θέση δίνονται από το σύστημα (Τ7, Τ13).
     */
    public static class ReceiveForm extends JPanel {
        private static final long serialVersionUID = 1L;
        private final DefaultTableModel rows = new DefaultTableModel(new Object[] {"#", "Τύπος", "ADR", "Εύθραυστο"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public Class<?> getColumnClass(int c) {
                return c >= 2 ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int c) {
                return c > 0;
            }
        };

        public ReceiveForm(Receipt receipt) {
            super(new BorderLayout(4, 4));
            setOpaque(false);
            add(new JLabel("Πελάτης " + receipt.getCustomer() + ", αναμένονται " + receipt.getExpectedPallets()
                    + " παλέτες"), BorderLayout.NORTH);
            JTable t = new JTable(rows);
            Theme.styleTable(t);
            t.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(new JComboBox<>(PalletType.values())));
            t.setFillsViewportHeight(true);
            JScrollPane sp = new JScrollPane(t);
            sp.getViewport().setBackground(Theme.WHITE);
            sp.setPreferredSize(new Dimension(460, 200));
            add(sp, BorderLayout.CENTER);
            JButton add = new JButton("+ Παλέτα");
            add.addActionListener(e -> addRow(PalletType.STANDARD, false, false));
            JButton remove = new JButton("- Αφαίρεση");
            remove.addActionListener(e -> {
                if (rows.getRowCount() > 0) {
                    rows.removeRow(rows.getRowCount() - 1);
                }
            });
            add(Gui.buttons(add, remove), BorderLayout.SOUTH);
            for (int i = 0; i < receipt.getExpectedPallets(); i++) {
                addRow(PalletType.STANDARD, false, false);
            }
        }

        public final void addRow(PalletType type, boolean adr, boolean fragile) {
            rows.addRow(new Object[] {rows.getRowCount() + 1, type, adr, fragile});
        }

        public List<PalletSpec> specs() {
            List<PalletSpec> list = new ArrayList<>();
            for (int i = 0; i < rows.getRowCount(); i++) {
                list.add(new PalletSpec((PalletType) rows.getValueAt(i, 1), (Boolean) rows.getValueAt(i, 2),
                        (Boolean) rows.getValueAt(i, 3)));
            }
            return list;
        }

        /** Για τα screenshots: αλλάζει τις σημαίες μιας γραμμής. */
        public void setRow(int row, PalletType type, boolean adr, boolean fragile) {
            rows.setValueAt(type, row, 1);
            rows.setValueAt(adr, row, 2);
            rows.setValueAt(fragile, row, 3);
        }
    }
}
