package com.logicore.ui.swing;

import com.logicore.model.PalletMovement;
import com.logicore.model.StoragePosition;
import com.logicore.model.User;
import com.logicore.model.Zone;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Οθόνη Αποθήκη: πληρότητα ανά ζώνη (Τ13), οι θέσεις με την παλέτα τους και οι κινήσεις παλετών (Τ24).
 */
public class WarehouseSection extends Section {

    private static final long serialVersionUID = 1L;

    private final Map<Zone, JProgressBar> bars = new EnumMap<>(Zone.class);
    private final JComboBox<Object> zoneFilter = new JComboBox<>();
    private final ListTableModel<StoragePosition> positions = new ListTableModel<>(
            new String[] {"Θέση", "Ζώνη", "Παλέτα", "Πελάτης", "Ενεργή"},
            p -> new Object[] {p.getCode(), p.getZone().getLabel(),
                p.getPallet() == null ? "ελεύθερη" : p.getPallet().getPalletCode(),
                p.getPallet() == null ? "-" : p.getPallet().getCustomer().toString(), Gui.yesNo(p.isActive())});
    private final ListTableModel<PalletMovement> movements = new ListTableModel<>(
            new String[] {"Χρόνος", "Κίνηση", "Πελάτης", "Παλέτα", "Αφορά", "Χρήστης"},
            m -> new Object[] {m.getMovedAt().format(Gui.SHORT_DATE_TIME), m.getKind().getLabel(),
                m.getPallet().getCustomer().getCustomerCode(), m.getPallet().getPalletCode(),
                m.getReceipt() != null ? m.getReceipt().getReceiptCode()
                    : m.getOrder() != null ? m.getOrder().getOrderCode() : "-",
                m.getUser().getUsername()});

    public WarehouseSection(Services services, User user) {
        super(services, user, "Αποθήκη");
        RoundedPanel occupancyCard = Gui.card("Πληρότητα ανά ζώνη");
        JPanel occupancy = Gui.body(new GridLayout(1, 3, 24, 0));
        occupancyCard.add(occupancy, BorderLayout.CENTER);
        for (Zone z : Zone.values()) {
            JProgressBar bar = new JProgressBar();
            bar.setStringPainted(true);
            bar.setBorderPainted(false);
            bar.setPreferredSize(new java.awt.Dimension(100, 24));
            bars.put(z, bar);
            JPanel p = Gui.body(new BorderLayout(4, 4));
            p.add(new JLabel("Ζώνη " + z.getLabel()), BorderLayout.NORTH);
            p.add(bar, BorderLayout.CENTER);
            occupancy.add(p);
        }

        zoneFilter.addItem("Όλες οι ζώνες");
        for (Zone z : Zone.values()) {
            zoneFilter.addItem(z);
        }
        zoneFilter.addActionListener(e -> refresh());
        RoundedPanel posPanel = Gui.card("Θέσεις αποθήκευσης");
        JPanel posBody = Gui.body(new BorderLayout(4, 4));
        posBody.add(Gui.form("Ζώνη:", zoneFilter), BorderLayout.NORTH);
        posBody.add(Gui.scroll(new JTable(positions)), BorderLayout.CENTER);
        posPanel.add(posBody, BorderLayout.CENTER);

        RoundedPanel movPanel = Gui.card("Κινήσεις παλετών");
        movPanel.add(Gui.scroll(new JTable(movements)), BorderLayout.CENTER);

        JPanel center = Gui.body(new BorderLayout(14, 14));
        center.add(occupancyCard, BorderLayout.NORTH);
        center.add(Gui.split(JSplitPane.HORIZONTAL_SPLIT, posPanel, movPanel, 0.45), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        actions(button("Νέα θέση αποθήκευσης", this::newPosition, User.Role.ADMIN));
    }

    @Override
    public void refresh() {
        for (Zone z : Zone.values()) {
            int total = (int) services.store().totalPositions(z);
            int used = total - (int) services.store().freePositions(z);
            JProgressBar bar = bars.get(z);
            bar.setMaximum(Math.max(total, 1));
            bar.setValue(used);
            bar.setString(used + " / " + total + " κατειλημμένες");
        }
        Object filter = zoneFilter.getSelectedItem();
        List<StoragePosition> list = new ArrayList<>();
        for (StoragePosition p : services.store().getPositions()) {
            if (!(filter instanceof Zone) || p.getZone() == filter) {
                list.add(p);
            }
        }
        positions.setRows(list);
        List<PalletMovement> movs = new ArrayList<>(services.store().getMovements());
        java.util.Collections.reverse(movs);   // οι πιο πρόσφατες πρώτες
        movements.setRows(movs);
    }

    private void newPosition() {
        PositionForm f = new PositionForm();
        if (Gui.ask(this, "Νέα θέση αποθήκευσης", f)) {
            services.masterData().addPosition(user, f.code.getText(), (Zone) f.zone.getSelectedItem());
        }
    }

    /** Φόρμα νέας θέσης αποθήκευσης σε ζώνη (Τ13). */
    public static class PositionForm extends JPanel {
        private static final long serialVersionUID = 1L;
        final JTextField code = new JTextField(10);
        final JComboBox<Zone> zone = new JComboBox<>(Zone.values());

        public PositionForm() {
            super(new BorderLayout());
            setOpaque(false);
            add(Gui.form("Κωδικός θέσης:", code, "Ζώνη:", zone));
        }

        /** Για τα mockups. */
        public void fill(String c, int zoneIndex) {
            code.setText(c);
            zone.setSelectedIndex(zoneIndex);
        }
    }
}
