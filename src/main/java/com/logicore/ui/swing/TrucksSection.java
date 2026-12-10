package com.logicore.ui.swing;

import com.logicore.model.Truck;
import com.logicore.model.TruckType;
import com.logicore.model.User;
import com.logicore.service.BusinessRuleException;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Οθόνη Φορτηγά: πινακίδα, τύπος, χωρητικότητα και θέσεις που περιμένουν φόρτωση (Τ19). */
public class TrucksSection extends Section {

    private static final long serialVersionUID = 1L;

    private final ListTableModel<Truck> trucks;

    public TrucksSection(Services services, User user) {
        super(services, user, "Φορτηγά");
        trucks = new ListTableModel<>(new String[] {"Πινακίδα", "Τύπος", "Χωρητικότητα", "Δεσμευμένες θέσεις", "Ενεργό"},
            t -> new Object[] {t.getPlate(), t.getTruckType().getLabel(), t.getCapacity(),
                services.orders().loadWaiting(t, null), Gui.yesNo(t.isActive())});
        add(Gui.table(new JTable(trucks)), BorderLayout.CENTER);
        actions(button("Νέο φορτηγό", this::newTruck, User.Role.ADMIN));
    }

    @Override
    public void refresh() {
        trucks.setRows(services.store().getTrucks());
    }

    private void newTruck() {
        TruckForm f = new TruckForm();
        if (Gui.ask(this, "Νέο φορτηγό", f)) {
            double cap;
            try {
                cap = Double.parseDouble(f.capacity.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new BusinessRuleException("Η χωρητικότητα πρέπει να είναι αριθμός");
            }
            services.masterData().addTruck(user, f.plate.getText(), (TruckType) f.type.getSelectedItem(), cap);
        }
    }

    /** Φόρμα νέου φορτηγού (Τ19). */
    public static class TruckForm extends javax.swing.JPanel {
        private static final long serialVersionUID = 1L;
        final JTextField plate = new JTextField(10);
        final JComboBox<TruckType> type = new JComboBox<>(TruckType.values());
        final JTextField capacity = new JTextField(5);

        public TruckForm() {
            super(new BorderLayout());
            setOpaque(false);
            add(Gui.form("Πινακίδα:", plate, "Τύπος:", type, "Χωρητικότητα (θέσεις standard):", capacity));
        }

        /** Για τα mockups. */
        public void fill(String p, int typeIndex, String cap) {
            plate.setText(p);
            type.setSelectedIndex(typeIndex);
            capacity.setText(cap);
        }
    }
}
