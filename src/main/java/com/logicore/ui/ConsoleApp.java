package com.logicore.ui;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.OrderStatus;
import com.logicore.model.OrderStatusHistory;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.PalletType;
import com.logicore.model.Receipt;
import com.logicore.model.ReceiptStatus;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.TruckType;
import com.logicore.model.User;
import com.logicore.model.Zone;
import com.logicore.service.AuthService;
import com.logicore.service.BusinessRuleException;
import com.logicore.service.DataStore;
import com.logicore.service.MasterDataService;
import com.logicore.service.OrderService;
import com.logicore.service.PalletDayCalculator;
import com.logicore.service.PalletSpec;
import com.logicore.service.ReceiptService;
import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Η εφαρμογή στο terminal: σύνδεση, κύριο μενού και υπομενού ανά ενότητα
 * (Πελάτες, Παραλαβές, Παραγγελίες, Αποθήκη, Φορτηγά, Χρήστες).
 * Κάθε ρόλος βλέπει μόνο τις ενότητες και τις επιλογές που του επιτρέπονται (Τ23).
 *
 * <p>Εδώ γίνεται μόνο η είσοδος και η εμφάνιση. Όλοι οι κανόνες είναι στα services
 * ({@code com.logicore.service}), ώστε το Swing GUI της επόμενης φάσης να τα χρησιμοποιήσει
 * όπως είναι, αλλάζοντας μόνο αυτή την κλάση.
 */
public class ConsoleApp {

    /** Μία επιλογή υπομενού: κείμενο, ποιοι ρόλοι τη βλέπουν και τι κάνει. */
    private static final class MenuItem {
        private final String label;
        private final Set<User.Role> roles;
        private final Runnable action;

        MenuItem(String label, Set<User.Role> roles, Runnable action) {
            this.label = label;
            this.roles = roles;
            this.action = action;
        }
    }

    /** Ενότητα του κύριου μενού με τις επιλογές της (υπομενού). */
    private static final class Submenu {
        private final String title;
        private final List<MenuItem> items = new ArrayList<>();

        Submenu(String title) {
            this.title = title;
        }

        Submenu add(String label, Set<User.Role> roles, Runnable action) {
            items.add(new MenuItem(label, roles, action));
            return this;
        }

        List<MenuItem> visibleTo(User.Role role) {
            List<MenuItem> list = new ArrayList<>();
            for (MenuItem m : items) {
                if (m.roles.contains(role)) {
                    list.add(m);
                }
            }
            return list;
        }
    }

    private static final Set<User.Role> ALL = EnumSet.allOf(User.Role.class);
    private static final Set<User.Role> CLERK = EnumSet.of(User.Role.CLERK);
    private static final Set<User.Role> WAREHOUSE = EnumSet.of(User.Role.WAREHOUSE);
    private static final Set<User.Role> ADMIN = EnumSet.of(User.Role.ADMIN);
    /** Όσοι αλλάζουν κατάσταση παραγγελίας: ο Υπάλληλος (Παραδόθηκε / Δεν παραδόθηκε) και ο Αποθηκάριος. */
    private static final Set<User.Role> ORDER_STATUS = EnumSet.of(User.Role.CLERK, User.Role.WAREHOUSE);

    private final DataStore store;
    private final ConsoleInput input;
    private final PrintStream out;
    private final AuthService auth;
    private final MasterDataService masterData;
    private final ReceiptService receipts;
    private final OrderService orders;
    private final PalletDayCalculator palletDays;
    private final List<Submenu> mainMenu = new ArrayList<>();
    private User current;

    public ConsoleApp(DataStore store, ConsoleInput input, PrintStream out) {
        this.store = store;
        this.input = input;
        this.out = out;
        Clock clock = Clock.systemDefaultZone();
        this.auth = new AuthService(store);
        this.masterData = new MasterDataService(store);
        this.receipts = new ReceiptService(store, clock);
        this.orders = new OrderService(store, clock);
        this.palletDays = new PalletDayCalculator(store);
        buildMenu();
    }

    private void buildMenu() {
        mainMenu.add(new Submenu("Πελάτες")
                .add("Πελάτες και καρτέλα πελάτη", ALL, this::customers)
                .add("Νέος πελάτης", EnumSet.of(User.Role.CLERK, User.Role.ADMIN), this::newCustomer));
        mainMenu.add(new Submenu("Παραλαβές")
                .add("Παραλαβές", ALL, this::listReceipts)
                .add("Αναγγελία παραλαβής", CLERK, this::announceReceipt)
                .add("Παραλαβή παλετών", WAREHOUSE, this::receivePallets)
                .add("Ακύρωση αναγγελίας", CLERK, this::cancelReceipt));
        mainMenu.add(new Submenu("Παραγγελίες")
                .add("Παραγγελίες και καρτέλα παραγγελίας", ALL, this::orders)
                .add("Νέα παραγγελία", CLERK, this::newOrder)
                .add("Ανάθεση φορτηγού", WAREHOUSE, this::assignTruck)
                .add("Αλλαγή κατάστασης / ακύρωση", ORDER_STATUS, this::changeOrderStatus));
        mainMenu.add(new Submenu("Αποθήκη")
                .add("Πληρότητα και θέσεις", ALL, this::warehouse)
                .add("Κινήσεις παλετών", ALL, this::listMovements)
                .add("Νέα θέση αποθήκευσης", ADMIN, this::newPosition));
        mainMenu.add(new Submenu("Φορτηγά")
                .add("Φορτηγά", ALL, this::listTrucks)
                .add("Νέο φορτηγό", ADMIN, this::newTruck));
        mainMenu.add(new Submenu("Χρήστες")
                .add("Χρήστες", ADMIN, this::listUsers)
                .add("Νέος χρήστης", ADMIN, this::newUser)
                .add("Ενεργοποίηση / απενεργοποίηση χρήστη", ADMIN, this::toggleUser));
    }

    /** Τρέχει την εφαρμογή μέχρι ο χρήστης να επιλέξει έξοδο ή να τελειώσει η είσοδος. */
    public void run() {
        out.println("=== LogiCore 3PL ===");
        try {
            while (login()) {
                showMainMenu();
            }
        } catch (ConsoleInput.EndOfInputException e) {
            out.println();
        }
        out.println("Αντίο.");
    }

    // =============================================================
    // Σύνδεση και μενού
    // =============================================================

    private boolean login() {
        while (true) {
            out.println();
            String username = input.line("Όνομα χρήστη (Enter για έξοδο): ");
            if (username.isEmpty()) {
                return false;
            }
            String password = input.line("Κωδικός: ");
            try {
                current = auth.login(username, password);
                out.println("Καλώς ήρθατε, " + current);
                return true;
            } catch (BusinessRuleException e) {
                out.println("  " + e.getMessage());
            }
        }
    }

    /** Κύριο μενού: μόνο οι ενότητες που έχουν τουλάχιστον μία επιλογή για τον ρόλο. */
    private void showMainMenu() {
        while (true) {
            List<Submenu> visible = new ArrayList<>();
            for (Submenu s : mainMenu) {
                if (!s.visibleTo(current.getRole()).isEmpty()) {
                    visible.add(s);
                }
            }
            out.println();
            out.println("=== Κύριο μενού (" + current.getRole().getLabel() + ") ===");
            for (int i = 0; i < visible.size(); i++) {
                out.printf("%2d. %s%n", i + 1, visible.get(i).title);
            }
            out.println(" 0. Αποσύνδεση");
            int choice = input.integer("Επιλογή: ", 0, visible.size());
            if (choice == 0) {
                current = null;
                return;
            }
            showSubmenu(visible.get(choice - 1));
        }
    }

    private void showSubmenu(Submenu menu) {
        List<MenuItem> items = menu.visibleTo(current.getRole());
        while (true) {
            out.println();
            out.println("--- " + menu.title + " ---");
            for (int i = 0; i < items.size(); i++) {
                out.printf("%2d. %s%n", i + 1, items.get(i).label);
            }
            out.println(" 0. Πίσω");
            int choice = input.integer("Επιλογή: ", 0, items.size());
            if (choice == 0) {
                return;
            }
            runSafely(items.get(choice - 1).action);
        }
    }

    /** Τρέχει μια ενέργεια και δείχνει τα λάθη των κανόνων ως μήνυμα, χωρίς να σταματά η εφαρμογή. */
    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (BusinessRuleException | IllegalArgumentException | IllegalStateException e) {
            out.println("  Λάθος: " + e.getMessage());
        }
    }

    // =============================================================
    // Επιλογή αντικειμένων
    // =============================================================

    private Customer pickCustomer() {
        listCustomers();
        int code = input.integer("Κωδικός πελάτη: ", 1, Integer.MAX_VALUE);
        return store.findCustomer(code).orElseThrow(() -> new BusinessRuleException("Δεν υπάρχει πελάτης " + code));
    }

    private CustomerOrder pickOrder() {
        listOrders();
        if (store.getOrders().isEmpty()) {
            throw new BusinessRuleException("Δεν υπάρχουν παραγγελίες");
        }
        String code = input.text("Κωδικός παραγγελίας: ");
        return findOrder(code);
    }

    private CustomerOrder findOrder(String code) {
        return store.findOrder(code).orElseThrow(() -> new BusinessRuleException("Δεν υπάρχει παραγγελία " + code));
    }

    private Receipt pickReceipt(ReceiptStatus status) {
        boolean any = false;
        for (Receipt r : store.getReceipts()) {
            if (r.getStatus() == status) {
                out.println("  " + r);
                any = true;
            }
        }
        if (!any) {
            throw new BusinessRuleException("Δεν υπάρχουν παραλαβές σε κατάσταση «" + status.getLabel() + "»");
        }
        String code = input.text("Κωδικός παραλαβής: ");
        return store.findReceipt(code).orElseThrow(() -> new BusinessRuleException("Δεν υπάρχει παραλαβή " + code));
    }

    private Truck pickTruck() {
        listTrucks();
        String plate = input.text("Πινακίδα: ");
        return store.findTruck(plate).orElseThrow(() -> new BusinessRuleException("Δεν υπάρχει φορτηγό " + plate));
    }

    private PalletType pickPalletType() {
        return input.choose("Τύπος παλέτας:", PalletType.values(), new String[] {
            "Standard (120 x 80 cm)", "Half (60 x 80 cm)"});
    }

    // =============================================================
    // Πελάτες
    // =============================================================

    private void listCustomers() {
        out.println("Πελάτες:");
        for (Customer c : store.getCustomers()) {
            out.println("  " + c + "  ΑΦΜ " + c.getVatNumber() + (c.isActive() ? "" : "  [ανενεργός]"));
        }
    }

    /** Λίστα πελατών και, αν δοθεί κωδικός, η καρτέλα του. */
    private void customers() {
        listCustomers();
        String code = input.line("Κωδικός για καρτέλα (Enter για επιστροφή): ");
        if (code.isEmpty()) {
            return;
        }
        int number;
        try {
            number = Integer.parseInt(code);
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("Ο κωδικός πελάτη είναι αριθμός");
        }
        customerCard(store.findCustomer(number)
                .orElseThrow(() -> new BusinessRuleException("Δεν υπάρχει πελάτης " + code)));
    }

    private void customerCard(Customer c) {
        out.println("Καρτέλα πελάτη " + c);
        out.println("  Τηλέφωνο: " + nvl(c.getContactPhone()) + "   Email: " + nvl(c.getContactEmail()));
        out.println("  Παλέτες:");
        for (Pallet p : store.palletsOf(c)) {
            String where = p.isInWarehouse() ? "στην αποθήκη" : "εκτός αποθήκης";
            String order = store.openOrderOf(p).map(o -> ", παραγγελία " + o.getOrderCode()).orElse("");
            out.println("    " + p + " (" + where + order + ")");
        }
        out.println("  Παλετοημέρες ανά μήνα (Standard / Half):");
        Map<YearMonth, Map<PalletType, Integer>> days = palletDays.byMonth(c, LocalDate.now());
        if (days.isEmpty()) {
            out.println("    -");
        }
        for (Map.Entry<YearMonth, Map<PalletType, Integer>> e : days.entrySet()) {
            out.printf("    %s: %d / %d%n", e.getKey(),
                    e.getValue().getOrDefault(PalletType.STANDARD, 0), e.getValue().getOrDefault(PalletType.HALF, 0));
        }
    }

    private void newCustomer() {
        String name = input.text("Επωνυμία: ");
        String vat = input.text("ΑΦΜ (9 ψηφία): ");
        String phone = input.line("Τηλέφωνο (Enter για κενό): ");
        String email = input.line("Email (Enter για κενό): ");
        Customer c = masterData.addCustomer(current, name, vat, phone, email);
        out.println("Καταχωρίστηκε ο πελάτης με κωδικό " + c.getCustomerCode() + ": " + c.getName());
    }

    // =============================================================
    // Παραλαβές
    // =============================================================

    private void listReceipts() {
        out.println("Παραλαβές:");
        if (store.getReceipts().isEmpty()) {
            out.println("  -");
        }
        for (Receipt r : store.getReceipts()) {
            out.println("  " + r);
        }
    }

    private void announceReceipt() {
        Customer c = pickCustomer();
        int expected = input.integer("Πόσες παλέτες θα φέρει: ", 1, 999);
        Receipt r = receipts.announce(current, c, expected);
        out.println("Καταχωρίστηκε η αναγγελία " + r);
    }

    private void cancelReceipt() {
        Receipt r = pickReceipt(ReceiptStatus.ANNOUNCED);
        receipts.cancel(current, r);
        out.println("Ακυρώθηκε η αναγγελία " + r.getReceiptCode());
    }

    private void receivePallets() {
        Receipt r = pickReceipt(ReceiptStatus.ANNOUNCED);
        int count = input.integer("Πόσες παλέτες ήρθαν: ", 1, 999);
        List<PalletSpec> specs = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            out.println("Παλέτα " + i + " από " + count);
            PalletType type = pickPalletType();
            boolean adr = input.yesNo("ADR;");
            boolean fragile = input.yesNo("Εύθραυστο;");
            specs.add(new PalletSpec(type, adr, fragile));
        }
        List<Pallet> created = receipts.receive(current, r, specs);
        out.println("Παραλήφθηκαν " + created.size() + " παλέτες:");
        for (Pallet p : created) {
            out.println("  " + p);
        }
    }

    // =============================================================
    // Παραγγελίες
    // =============================================================

    private void listOrders() {
        out.println("Παραγγελίες:");
        if (store.getOrders().isEmpty()) {
            out.println("  -");
        }
        for (CustomerOrder o : store.getOrders()) {
            out.println("  " + o);
        }
    }

    /** Λίστα παραγγελιών και, αν δοθεί κωδικός, η καρτέλα της με το ιστορικό. */
    private void orders() {
        listOrders();
        if (store.getOrders().isEmpty()) {
            return;
        }
        String code = input.line("Κωδικός για καρτέλα (Enter για επιστροφή): ");
        if (!code.isEmpty()) {
            orderCard(findOrder(code));
        }
    }

    private void orderCard(CustomerOrder o) {
        out.println("Παραγγελία " + o.getOrderCode() + " του πελάτη " + o.getCustomer());
        out.println("  Προς: " + o.getAddressText() + ", ΤΚ " + o.getPostalCode());
        out.println("  On Demand: " + o.getOnDemandDate().format(ConsoleInput.DATE)
                + "   Κατάσταση: " + o.getStatus().getLabel()
                + "   Φορτηγό: " + (o.getTruck() == null ? "-" : o.getTruck().getPlate()));
        out.println("  Παλέτες (" + o.totalEquivalent() + " θέσεις standard):");
        for (Pallet p : o.getPallets()) {
            out.println("    " + p);
        }
        out.println("  Ιστορικό:");
        for (OrderStatusHistory h : o.getHistory()) {
            out.println("    " + h);
        }
    }

    private void newOrder() {
        Customer c = pickCustomer();
        List<Pallet> free = new ArrayList<>();
        for (Pallet p : store.palletsOf(c)) {
            if (p.isInWarehouse() && store.openOrderOf(p).isEmpty()) {
                free.add(p);
            }
        }
        if (free.isEmpty()) {
            throw new BusinessRuleException("Ο πελάτης δεν έχει ελεύθερες παλέτες στην αποθήκη");
        }
        out.println("Ελεύθερες παλέτες:");
        for (Pallet p : free) {
            out.println("  " + p);
        }
        List<Pallet> chosen = new ArrayList<>();
        while (true) {
            String code = input.line("Κωδικός παλέτας (Enter για τέλος): ");
            if (code.isEmpty()) {
                break;
            }
            store.findPallet(c, code).filter(free::contains).ifPresentOrElse(p -> {
                if (!chosen.contains(p)) {
                    chosen.add(p);
                }
            }, () -> out.println("  Δεν είναι ελεύθερη παλέτα του πελάτη: " + code));
        }
        String tk = input.text("ΤΚ παράδοσης (5 ψηφία): ");
        String address = input.text("Διεύθυνση παράδοσης: ");
        LocalDate date = input.date("Ημερομηνία On Demand");
        CustomerOrder o = orders.create(current, c, tk, address, date, chosen);
        out.println("Καταχωρίστηκε η παραγγελία " + o);
    }

    private void assignTruck() {
        CustomerOrder o = pickOrder();
        Truck t = pickTruck();
        orders.assignTruck(current, o, t);
        out.println(o.getOrderCode() + " → φορτηγό " + t.getPlate() + " (δεσμευμένες θέσεις "
                + orders.loadWaiting(t, null) + " / " + t.getCapacity() + ")");
    }

    /**
     * Μία επιλογή για όλες τις αλλαγές κατάστασης: δείχνει μόνο τις επόμενες καταστάσεις
     * που επιτρέπονται και που κάνει ο ρόλος του χρήστη (Τ23). Για τον Αποθηκάριο περιλαμβάνει
     * και την ακύρωση, για τον Υπάλληλο τα Παραδόθηκε / Δεν παραδόθηκε.
     */
    private void changeOrderStatus() {
        CustomerOrder o = pickOrder();
        List<OrderStatus> options = new ArrayList<>();
        for (OrderStatus s : o.getStatus().nextAllowed()) {
            if (s.requiredRole() == current.getRole()) {
                options.add(s);
            }
        }
        if (options.isEmpty()) {
            throw new BusinessRuleException("Από «" + o.getStatus().getLabel()
                    + "» δεν υπάρχει αλλαγή που να κάνει ο ρόλος " + current.getRole().getLabel());
        }
        String[] labels = new String[options.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = options.get(i).getLabel();
        }
        OrderStatus next = input.choose("Από «" + o.getStatus().getLabel() + "» σε:",
                options.toArray(new OrderStatus[0]), labels);
        if (next == OrderStatus.CANCELLED && !input.yesNo("Ακύρωση της " + o.getOrderCode() + ";")) {
            return;
        }
        orders.changeStatus(current, o, next);
        out.println(o.getOrderCode() + " → " + o.getStatus().getLabel());
    }

    // =============================================================
    // Αποθήκη
    // =============================================================

    /** Πληρότητα ανά ζώνη και, αν ζητηθεί, οι θέσεις μιας ζώνης. */
    private void warehouse() {
        out.println("Πληρότητα αποθήκης:");
        for (Zone z : Zone.values()) {
            long total = store.totalPositions(z);
            long used = total - store.freePositions(z);
            out.printf("  Ζώνη %-8s %d / %d κατειλημμένες%n", z.getLabel(), used, total);
        }
        if (input.yesNo("Προβολή θέσεων μιας ζώνης;")) {
            Zone zone = input.choose("Ζώνη:", Zone.values(), new String[] {"Standard", "Half", "ADR"});
            for (StoragePosition p : store.getPositions()) {
                if (p.getZone() == zone) {
                    out.println("  " + p);
                }
            }
        }
    }

    private void listMovements() {
        out.println("Κινήσεις παλετών:");
        if (store.getMovements().isEmpty()) {
            out.println("  -");
        }
        for (PalletMovement m : store.getMovements()) {
            out.println("  " + m);
        }
    }

    private void newPosition() {
        String code = input.text("Κωδικός θέσης: ");
        Zone zone = input.choose("Ζώνη:", Zone.values(), new String[] {"Standard", "Half", "ADR"});
        StoragePosition p = masterData.addPosition(current, code, zone);
        out.println("Δημιουργήθηκε η θέση " + p);
    }

    // =============================================================
    // Φορτηγά και χρήστες
    // =============================================================

    private void listTrucks() {
        out.println("Φορτηγά:");
        for (Truck t : store.getTrucks()) {
            out.println("  " + t + (t.isActive() ? "" : "  [ανενεργό]"));
        }
    }

    private void newTruck() {
        String plate = input.text("Πινακίδα: ");
        TruckType type = input.choose("Τύπος:", TruckType.values(), new String[] {
            TruckType.SMALL.getLabel(), TruckType.LARGE.getLabel()});
        double capacity = input.positiveDecimal("Χωρητικότητα (θέσεις standard): ");
        Truck t = masterData.addTruck(current, plate, type, capacity);
        out.println("Καταχωρίστηκε το φορτηγό " + t);
    }

    private void listUsers() {
        out.println("Χρήστες:");
        for (User u : store.getUsers()) {
            out.println("  " + u.getUsername() + "  " + u + (u.isActive() ? "" : "  [ανενεργός]"));
        }
    }

    private void newUser() {
        String username = input.text("Όνομα χρήστη: ");
        String fullName = input.text("Ονοματεπώνυμο: ");
        String password = input.text("Κωδικός: ");
        User.Role[] roles = User.Role.values();
        String[] labels = new String[roles.length];
        for (int i = 0; i < roles.length; i++) {
            labels[i] = roles[i].getLabel();
        }
        User.Role role = input.choose("Ρόλος:", roles, labels);
        User u = masterData.addUser(current, username, fullName, password, role);
        out.println("Δημιουργήθηκε ο χρήστης " + u.getUsername());
    }

    private void toggleUser() {
        listUsers();
        String username = input.text("Όνομα χρήστη: ");
        User u = store.findUser(username).orElseThrow(() -> new BusinessRuleException("Δεν υπάρχει χρήστης " + username));
        masterData.setUserActive(current, u, !u.isActive());
        out.println(u.getUsername() + (u.isActive() ? " ενεργός" : " ανενεργός"));
    }

    private static String nvl(String s) {
        return s == null ? "-" : s;
    }
}
