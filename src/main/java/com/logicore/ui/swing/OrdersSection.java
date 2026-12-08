package com.logicore.ui.swing;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.OrderStatus;
import com.logicore.model.OrderStatusHistory;
import com.logicore.model.Pallet;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.service.BusinessRuleException;
import com.logicore.service.DataStore;
import com.logicore.service.OrderService;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Οθόνη Παραγγελίες: λίστα, καρτέλα με παλέτες και ιστορικό (Τ24), νέα παραγγελία,
 * ανάθεση φορτηγού και αλλαγή κατάστασης μόνο προς τις επιτρεπτές καταστάσεις του ρόλου (Τ23).
 */
public class OrdersSection extends Section {

    private static final long serialVersionUID = 1L;

    private final ListTableModel<CustomerOrder> orders = new ListTableModel<>(
            new String[] {"Κωδικός", "Πελάτης", "ΤΚ", "On Demand", "Παλέτες", "Θέσεις", "Φορτηγό", "Κατάσταση"},
            o -> new Object[] {o.getOrderCode(), o.getCustomer().toString(), o.getPostalCode(),
                o.getOnDemandDate().format(Gui.DATE), o.getPallets().size(), o.totalEquivalent(),
                o.getTruck() == null ? "-" : o.getTruck().getPlate(), o.getStatus().getLabel()});
    private final JTable table = new JTable(orders);
    private final JLabel cardTitle = new JLabel("Επιλέξτε παραγγελία για να δείτε την καρτέλα της.");
    private final ListTableModel<Pallet> pallets = new ListTableModel<>(
            new String[] {"Παλέτα", "Τύπος", "Σημαίες", "Θέση"},
            p -> new Object[] {p.getPalletCode(), p.getPalletType().getLabel(), p.flagsText(),
                p.getPosition() == null ? "-" : p.getPosition().getCode()});
    private final ListTableModel<OrderStatusHistory> history = new ListTableModel<>(
            new String[] {"Χρόνος", "Από", "Σε", "Χρήστης"},
            h -> new Object[] {h.getChangedAt().format(Gui.DATE_TIME),
                h.getFromStatus() == null ? "-" : h.getFromStatus().getLabel(), h.getToStatus().getLabel(),
                h.getChangedBy().getUsername()});

    public OrdersSection(Services services, User user) {
        super(services, user, "Παραγγελίες");
        RoundedPanel card = Gui.card("Καρτέλα παραγγελίας");
        JPanel body = Gui.body(new BorderLayout(4, 6));
        body.add(cardTitle, BorderLayout.NORTH);
        JPanel tables = Gui.body(new GridLayout(1, 2, 16, 0));
        tables.add(Gui.scroll(new JTable(pallets)));
        tables.add(Gui.scroll(new JTable(history)));
        body.add(tables, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);
        add(Gui.split(JSplitPane.VERTICAL_SPLIT, Gui.table(table), card, 0.45), BorderLayout.CENTER);
        actions(
                button("Νέα παραγγελία", this::newOrder, User.Role.CLERK),
                button("Ανάθεση φορτηγού", this::assignTruck, User.Role.WAREHOUSE),
                button("Αλλαγή κατάστασης / ακύρωση", this::changeStatus, User.Role.CLERK, User.Role.WAREHOUSE));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showCard();
            }
        });
    }

    @Override
    public void refresh() {
        int row = table.getSelectedRow();
        orders.setRows(services.store().getOrders());
        if (row >= 0 && row < orders.getRowCount()) {
            table.setRowSelectionInterval(row, row);
        }
        showCard();
    }

    public void select(int row) {
        table.setRowSelectionInterval(row, row);
    }

    private void showCard() {
        CustomerOrder o = orders.getRow(table.getSelectedRow());
        if (o == null) {
            cardTitle.setText("Επιλέξτε παραγγελία για να δείτε την καρτέλα της.");
            pallets.setRows(List.of());
            history.setRows(List.of());
            return;
        }
        cardTitle.setText(o.getOrderCode() + "  " + o.getCustomer() + "  ·  Προς: " + o.getAddressText() + ", ΤΚ "
                + o.getPostalCode() + "   (αριστερά οι παλέτες, δεξιά το ιστορικό)");
        pallets.setRows(o.getPallets());
        history.setRows(o.getHistory());
    }

    private CustomerOrder selected() {
        CustomerOrder o = orders.getRow(table.getSelectedRow());
        if (o == null) {
            throw new BusinessRuleException("Επιλέξτε παραγγελία από τον πίνακα");
        }
        return o;
    }

    private void newOrder() {
        NewOrderForm form = new NewOrderForm(services.store());
        if (Gui.ask(this, "Νέα παραγγελία", form)) {
            CustomerOrder o = services.orders().create(user, form.customer(), form.postalCode.getText(),
                    form.address.getText(), form.date(), form.palletList.getSelectedValuesList());
            Gui.info(this, "Καταχωρίστηκε η παραγγελία " + o.getOrderCode());
        }
    }

    private void assignTruck() {
        CustomerOrder o = selected();
        AssignTruckForm form = new AssignTruckForm(services, o);
        if (Gui.ask(this, "Ανάθεση φορτηγού στην " + o.getOrderCode(), form)) {
            services.orders().assignTruck(user, o, (Truck) form.truck.getSelectedItem());
        }
    }

    private void changeStatus() {
        CustomerOrder o = selected();
        StatusForm form = new StatusForm(o, user);
        if (form.options.getItemCount() == 0) {
            throw new BusinessRuleException("Από «" + o.getStatus().getLabel() + "» δεν υπάρχει αλλαγή που να κάνει ο ρόλος "
                    + user.getRole().getLabel());
        }
        if (Gui.ask(this, "Αλλαγή κατάστασης " + o.getOrderCode(), form)) {
            OrderStatus next = (OrderStatus) form.options.getSelectedItem();
            if (next == OrderStatus.CANCELLED && !Gui.confirm(this, "Ακύρωση παραγγελίας", "Να ακυρωθεί η παραγγελία "
                    + o.getOrderCode() + ";\nΟι παλέτες της θα επιστρέψουν στην αποθήκη.")) {
                return;
            }
            services.orders().changeStatus(user, o, next);
        }
    }

    /**
     * Φόρμα νέας παραγγελίας: πελάτης, οι ελεύθερες παλέτες του (στην αποθήκη και όχι σε άλλη ανοιχτή
     * παραγγελία, Τ11, Τ17), ΤΚ, διεύθυνση και ημερομηνία On Demand (Τ15, Τ16).
     */
    public static class NewOrderForm extends JPanel {
        private static final long serialVersionUID = 1L;
        private final transient DataStore store;
        final JComboBox<Customer> customerBox;
        final DefaultListModel<Pallet> freePallets = new DefaultListModel<>();
        final JList<Pallet> palletList = new JList<>(freePallets);
        final JTextField postalCode = new JTextField(5);
        final JTextField address = new JTextField(30);
        final JTextField onDemand = new JTextField(LocalDate.now().format(Gui.DATE), 10);
        final JLabel hint = new JLabel();

        public NewOrderForm(DataStore store) {
            super(new BorderLayout(4, 4));
            setOpaque(false);
            this.store = store;
            customerBox = new JComboBox<>(store.getCustomers().toArray(new Customer[0]));
            customerBox.addActionListener(e -> loadPallets());
            JScrollPane sp = new JScrollPane(palletList);
            sp.setPreferredSize(new Dimension(420, 140));
            sp.setBorder(new RoundedBorder(Theme.LINE, 8));
            hint.setFont(Theme.font(java.awt.Font.PLAIN, 12));
            hint.setForeground(Theme.TEXT);
            JPanel palletBox = new JPanel(new BorderLayout(0, 4));
            palletBox.setOpaque(false);
            palletBox.add(sp, BorderLayout.CENTER);
            palletBox.add(hint, BorderLayout.SOUTH);
            add(Gui.form("Πελάτης:", customerBox, "Παλέτες (Ctrl+κλικ για πολλές):", palletBox,
                    "ΤΚ (5 ψηφία):", postalCode, "Διεύθυνση:", address, "On Demand (ηη/μμ/εεεε):", onDemand));
            loadPallets();
        }

        Customer customer() {
            return (Customer) customerBox.getSelectedItem();
        }

        LocalDate date() {
            try {
                return LocalDate.parse(onDemand.getText().trim(), Gui.DATE);
            } catch (DateTimeParseException e) {
                throw new BusinessRuleException("Μη έγκυρη ημερομηνία On Demand: " + onDemand.getText());
            }
        }

        private void loadPallets() {
            freePallets.clear();
            Customer c = customer();
            if (c == null) {
                return;
            }
            for (Pallet p : store.palletsOf(c)) {
                if (p.isInWarehouse() && store.openOrderOf(p).isEmpty()) {
                    freePallets.addElement(p);
                }
            }
            hint.setText(freePallets.isEmpty() ? "Ο πελάτης δεν έχει διαθέσιμες παλέτες στην αποθήκη."
                    : "Μόνο παλέτες στην αποθήκη που δεν είναι σε άλλη παραγγελία.");
        }

        /** Για τα screenshots: συμπληρώνει τη φόρμα. */
        public void fill(int customerIndex, String tk, String addr, int... palletIndexes) {
            customerBox.setSelectedIndex(customerIndex);
            postalCode.setText(tk);
            address.setText(addr);
            palletList.setSelectedIndices(palletIndexes);
        }
    }

    /** Φόρμα ανάθεσης φορτηγού: δείχνει για κάθε φορτηγό πόσες θέσεις έχουν ήδη δεσμευτεί. */
    public static class AssignTruckForm extends JPanel {
        private static final long serialVersionUID = 1L;
        final JComboBox<Truck> truck;

        public AssignTruckForm(Services services, CustomerOrder order) {
            super(new BorderLayout(4, 4));
            setOpaque(false);
            List<Truck> active = new ArrayList<>();
            for (Truck t : services.store().getTrucks()) {
                if (t.isActive()) {
                    active.add(t);
                }
            }
            truck = new JComboBox<>(active.toArray(new Truck[0]));
            OrderService os = services.orders();
            JPanel loads = new JPanel(new GridLayout(0, 1));
            loads.setOpaque(false);
            for (Truck t : active) {
                loads.add(new JLabel(t.getPlate() + ": δεσμευμένες " + os.loadWaiting(t, order) + " από "
                        + t.getCapacity() + " θέσεις"));
            }
            add(Gui.form("Παραγγελία:", new JLabel(order.getOrderCode() + " (" + order.totalEquivalent()
                    + " θέσεις standard)"), "Φορτηγό:", truck), BorderLayout.NORTH);
            add(loads, BorderLayout.CENTER);
        }
    }

    /** Φόρμα αλλαγής κατάστασης: μόνο οι επόμενες καταστάσεις που κάνει ο ρόλος του χρήστη. */
    public static class StatusForm extends JPanel {
        private static final long serialVersionUID = 1L;
        final JComboBox<OrderStatus> options = new JComboBox<>();

        public StatusForm(CustomerOrder order, User user) {
            super(new BorderLayout());
            setOpaque(false);
            for (OrderStatus s : order.getStatus().nextAllowed()) {
                if (s.requiredRole() == user.getRole()) {
                    options.addItem(s);
                }
            }
            add(Gui.form("Τρέχουσα κατάσταση:", new JLabel(order.getStatus().getLabel()), "Νέα κατάσταση:", options));
        }
    }
}
