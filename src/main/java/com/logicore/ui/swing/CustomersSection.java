package com.logicore.ui.swing;

import com.logicore.model.Customer;
import com.logicore.model.Pallet;
import com.logicore.model.PalletType;
import com.logicore.model.User;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Οθόνη Πελάτες: λίστα πελατών και, για τον επιλεγμένο, η καρτέλα του
 * με τις παλέτες και τις παλετοημέρες ανά μήνα και τύπο (Τ27).
 */
public class CustomersSection extends Section {

    private static final long serialVersionUID = 1L;

    private final ListTableModel<Customer> customers = new ListTableModel<>(
            new String[] {"Κωδικός", "Επωνυμία", "ΑΦΜ", "Τηλέφωνο", "Email", "Ενεργός"},
            c -> new Object[] {c.getCustomerCode(), c.getName(), c.getVatNumber(), Gui.nvl(c.getContactPhone()),
                Gui.nvl(c.getContactEmail()), Gui.yesNo(c.isActive())});
    private final JTable customerTable = new JTable(customers);
    private final JLabel cardTitle = new JLabel("Επιλέξτε πελάτη για να δείτε την καρτέλα του.");
    private final ListTableModel<Pallet> pallets;
    private final ListTableModel<Object[]> palletDays = new ListTableModel<>(
            new String[] {"Μήνας", "Standard", "Half"}, row -> row);

    public CustomersSection(Services services, User user) {
        super(services, user, "Πελάτες");
        pallets = new ListTableModel<>(new String[] {"Παλέτα", "Τύπος", "Σημαίες", "Θέση", "Παραγγελία"},
            p -> new Object[] {p.getPalletCode(), p.getPalletType().getLabel(), p.flagsText(),
                p.getPosition() == null ? "εκτός αποθήκης" : p.getPosition().getCode(),
                services.store().openOrderOf(p).map(o -> o.getOrderCode()).orElse("-")});

        RoundedPanel card = Gui.card("Καρτέλα πελάτη");
        JPanel body = Gui.body(new BorderLayout(4, 6));
        body.add(cardTitle, BorderLayout.NORTH);
        JPanel tables = Gui.body(new GridLayout(1, 2, 16, 0));
        tables.add(Gui.scroll(new JTable(pallets)));
        tables.add(Gui.scroll(new JTable(palletDays)));
        body.add(tables, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);
        add(Gui.split(JSplitPane.VERTICAL_SPLIT, Gui.table(customerTable), card, 0.45), BorderLayout.CENTER);
        actions(button("Νέος πελάτης", this::newCustomer, User.Role.CLERK, User.Role.ADMIN));

        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showCard();
            }
        });
    }

    @Override
    public void refresh() {
        customers.setRows(services.store().getCustomers());
        showCard();
    }

    /** Επιλέγει πελάτη στον πίνακα (χρήσιμο και για τα screenshots). */
    public void select(int row) {
        customerTable.setRowSelectionInterval(row, row);
    }

    private void showCard() {
        Customer c = customers.getRow(customerTable.getSelectedRow());
        if (c == null) {
            cardTitle.setText("Επιλέξτε πελάτη για να δείτε την καρτέλα του.");
            pallets.setRows(List.of());
            palletDays.setRows(List.of());
            return;
        }
        cardTitle.setText(c.getCustomerCode() + " - " + c.getName() + "   (αριστερά οι παλέτες, δεξιά οι παλετοημέρες)");
        pallets.setRows(services.store().palletsOf(c));
        List<Object[]> rows = new ArrayList<>();
        Map<YearMonth, Map<PalletType, Integer>> days = services.palletDays().byMonth(c, LocalDate.now());
        for (Map.Entry<YearMonth, Map<PalletType, Integer>> e : days.entrySet()) {
            rows.add(new Object[] {e.getKey(), e.getValue().getOrDefault(PalletType.STANDARD, 0),
                e.getValue().getOrDefault(PalletType.HALF, 0)});
        }
        palletDays.setRows(rows);
    }

    private void newCustomer() {
        CustomerForm form = new CustomerForm();
        if (Gui.ask(this, "Νέος πελάτης", form)) {
            Customer c = services.masterData().addCustomer(user, form.name.getText(), form.vat.getText(),
                    form.phone.getText(), form.email.getText());
            Gui.info(this, "Καταχωρίστηκε ο πελάτης με κωδικό " + c.getCustomerCode());
        }
    }

    /** Φόρμα νέου πελάτη. Ο κωδικός δεν ζητείται: τον δίνει το σύστημα. */
    public static class CustomerForm extends JPanel {
        private static final long serialVersionUID = 1L;
        final JTextField name = new JTextField(25);
        final JTextField vat = new JTextField(9);
        final JTextField phone = new JTextField(15);
        final JTextField email = new JTextField(25);

        public CustomerForm() {
            super(new BorderLayout());
            setOpaque(false);
            add(Gui.form("Επωνυμία:", name, "ΑΦΜ (9 ψηφία):", vat, "Τηλέφωνο:", phone, "Email:", email));
        }

        /** Για τα mockups. */
        public void fill(String n, String v, String p, String e) {
            name.setText(n);
            vat.setText(v);
            phone.setText(p);
            email.setText(e);
        }
    }
}
