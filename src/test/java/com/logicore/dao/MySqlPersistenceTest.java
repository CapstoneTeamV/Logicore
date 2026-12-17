package com.logicore.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.MovementKind;
import com.logicore.model.OrderStatus;
import com.logicore.model.Pallet;
import com.logicore.model.PalletType;
import com.logicore.model.Receipt;
import com.logicore.model.ReceiptStatus;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.service.DataAccessException;
import com.logicore.service.DataStore;
import com.logicore.service.PalletSpec;
import com.logicore.service.Services;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Η εφαρμογή πάνω σε πραγματική MySQL: το σχήμα στήνεται από το {@code logicore_db.sql} πριν από κάθε test,
 * οι αλλαγές γράφονται από τα services, και μετά από «επανεκκίνηση» (νέο DataStore από τη βάση) όλα είναι ίδια.
 *
 * <p>Τρέχει όταν υπάρχει η μεταβλητή περιβάλλοντος {@code LOGICORE_TEST_DB_URL}
 * (π.χ. {@code jdbc:mysql://localhost:3306/logicore_test}), με {@code LOGICORE_TEST_DB_USER} και
 * {@code LOGICORE_TEST_DB_PASSWORD}. Στο GitHub Actions η MySQL ξεκινά ως service (build.yml).
 * Η βάση του test σβήνεται και ξαναφτιάχνεται: μη δώσετε τη βάση που δουλεύετε.
 */
@EnabledIfEnvironmentVariable(named = "LOGICORE_TEST_DB_URL", matches = ".+")
class MySqlPersistenceTest {

    private final List<JdbcPersistence> opened = new ArrayList<>();

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(System.getenv("LOGICORE_TEST_DB_URL"),
                System.getenv("LOGICORE_TEST_DB_USER"), System.getenv("LOGICORE_TEST_DB_PASSWORD"));
    }

    /** Εκτελεί ένα αρχείο SQL του repository, χωρίς τις εντολές CREATE DATABASE και USE. */
    private static void runScript(Connection con, String file) throws IOException, SQLException {
        StringBuilder sql = new StringBuilder();
        for (String line : Files.readAllLines(Path.of(file), StandardCharsets.UTF_8)) {
            int comment = line.indexOf("--");
            sql.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        try (Statement st = con.createStatement()) {
            for (String stmt : sql.toString().split(";\\s*\\n")) {
                String s = stmt.trim();
                if (!s.isEmpty() && !s.startsWith("CREATE DATABASE") && !s.startsWith("USE ")) {
                    st.execute(s);
                }
            }
        }
    }

    private static void execute(String sql) throws SQLException {
        try (Connection con = connect(); Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    @BeforeEach
    void freshSchema() throws Exception {
        try (Connection con = connect(); Statement st = con.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            st.execute("DROP VIEW IF EXISTS v_pallet_days");
            for (String t : List.of("pallet_movement", "order_status_history", "order_pallet", "customer_order",
                    "pallet", "receipt", "truck", "storage_position", "customer", "app_user")) {
                st.execute("DROP TABLE IF EXISTS " + t);
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
            runScript(con, "logicore_db.sql");
        }
    }

    @AfterEach
    void closeConnections() {
        opened.forEach(JdbcPersistence::close);
    }

    /** Νέο DataStore από τη βάση, όπως στην εκκίνηση της εφαρμογής. */
    private Services openApp() throws SQLException {
        JdbcPersistence p = new JdbcPersistence(connect());
        opened.add(p);
        return new Services(DataStore.open(p));
    }

    @Test
    void emptyDatabaseGetsTheDemoDataAndKeepsIt() throws Exception {
        Services first = openApp();
        assertTrue(first.store().isPersistent());
        assertEquals(4, first.store().getUsers().size());

        Services again = openApp();
        assertEquals(4, again.store().getUsers().size());
        assertEquals(2, again.store().getCustomers().size());
        assertEquals(20, again.store().getPositions().size());
        assertEquals(2, again.store().getTrucks().size());
        assertEquals(1001, again.store().getCustomers().get(0).getCustomerCode());
        assertEquals("clerk", again.auth().login("clerk", "1234").getUsername());
    }

    @Test
    void wholeOrderFlowSurvivesARestart() throws Exception {
        Services s = openApp();
        User admin = s.store().findUser("admin").orElseThrow();
        User clerk = s.store().findUser("clerk").orElseThrow();
        User wh = s.store().findUser("warehouse").orElseThrow();
        Customer c = s.masterData().addCustomer(clerk, "Τεστ ΑΕ", "123456789", "2310000000", "info@test.gr");
        Truck truck = s.store().findTruck("ΝΗΒ-5678").orElseThrow();

        Receipt r = s.receipts().announce(clerk, c, 3);
        List<Pallet> pallets = s.receipts().receive(wh, r, List.of(new PalletSpec(PalletType.STANDARD, false, false),
                new PalletSpec(PalletType.HALF, true, false), new PalletSpec(PalletType.STANDARD, false, true)));
        CustomerOrder o = s.orders().create(clerk, c, "54625", "Εγνατίας 100", LocalDate.now(), pallets.subList(0, 2));
        s.orders().changeStatus(wh, o, OrderStatus.IN_PROCESS);
        s.orders().assignTruck(wh, o, truck);
        for (OrderStatus next : List.of(OrderStatus.CHECKED, OrderStatus.LOADED, OrderStatus.IN_TRANSIT,
                OrderStatus.NOT_DELIVERED, OrderStatus.IN_PROCESS)) {
            s.orders().changeStatus(next.requiredRole() == User.Role.CLERK ? clerk : wh, o, next);
        }
        Receipt cancelled = s.receipts().announce(clerk, c, 1);
        s.receipts().cancel(clerk, cancelled);
        s.masterData().setUserActive(admin, s.store().findUser("manager").orElseThrow(), false);

        Services back = openApp();
        DataStore db = back.store();
        Customer c2 = db.findCustomer(c.getCustomerCode()).orElseThrow();
        assertEquals("info@test.gr", c2.getContactEmail());
        assertEquals(ReceiptStatus.RECEIVED, db.findReceipt(r.getReceiptCode()).orElseThrow().getStatus());
        assertEquals("warehouse", db.findReceipt(r.getReceiptCode()).orElseThrow().getReceivedBy().getUsername());
        assertEquals(ReceiptStatus.CANCELLED, db.findReceipt(cancelled.getReceiptCode()).orElseThrow().getStatus());
        assertFalse(db.findUser("manager").orElseThrow().isActive());

        CustomerOrder o2 = db.findOrder(o.getOrderCode()).orElseThrow();
        assertEquals(OrderStatus.IN_PROCESS, o2.getStatus());
        assertNull(o2.getTruck());                                  // επαναδρομολόγηση: χωρίς φορτηγό
        assertEquals(o.getHistory().size(), o2.getHistory().size());
        assertEquals(7, o2.getHistory().size());
        assertEquals(OrderStatus.NOT_DELIVERED, o2.getHistory().get(6).getFromStatus());
        assertEquals(2, o2.getPallets().size());

        List<Pallet> back3 = db.palletsOf(c2);
        assertEquals(3, back3.size());
        assertTrue(back3.stream().allMatch(Pallet::isInWarehouse)); // επέστρεψαν σε θέση
        assertEquals("ADR", back3.get(1).flagsText());
        assertEquals(7, db.getMovements().size());                  // 3 είσοδοι, 2 έξοδοι, 2 επιστροφές
        assertEquals(2, db.getMovements().stream().filter(m -> m.getKind() == MovementKind.RETURN).count());
        assertEquals(palletDaysFromView(c2.getCustomerId()), back.palletDays().byMonth(c2, LocalDate.now()));
    }

    @Test
    void demoScriptLoadsAndItsUsersCanLogIn() throws Exception {
        try (Connection con = connect()) {
            runScript(con, "db/logicore_demo_data.sql");
        }
        Services s = openApp();
        for (String u : List.of("admin", "clerk", "warehouse", "manager")) {
            assertNotNull(s.auth().login(u, "1234"));
        }
        CustomerOrder o = s.store().findOrder("ORD-0001").orElseThrow();
        assertEquals(o.getStatus(), o.getHistory().get(o.getHistory().size() - 1).getToStatus());
        Customer c = s.store().findCustomer(1001).orElseThrow();
        assertEquals(palletDaysFromView(c.getCustomerId()), s.palletDays().byMonth(c, LocalDate.now()));
        // ο επόμενος κωδικός συνεχίζει μετά από όσα έχει ήδη η βάση
        User clerk = s.store().findUser("clerk").orElseThrow();
        assertEquals(1003, s.masterData().addCustomer(clerk, "Νέος ΑΕ", "111111111", null, null).getCustomerCode());
    }

    @Test
    void failedDatabaseWriteRollsBackEverything() throws Exception {
        Services s = openApp();
        User clerk = s.store().findUser("clerk").orElseThrow();
        User wh = s.store().findUser("warehouse").orElseThrow();
        Receipt r = s.receipts().announce(clerk, s.store().findCustomer(1001).orElseThrow(), 2);

        // η βάση αρνείται τις κινήσεις εισόδου: οι παλέτες έχουν ήδη γραφτεί όταν αποτυγχάνει η πρώτη κίνηση
        execute("ALTER TABLE pallet_movement ADD CONSTRAINT ck_test_no_in CHECK (kind <> 'IN')");
        List<PalletSpec> specs = List.of(new PalletSpec(PalletType.STANDARD, false, false),
                new PalletSpec(PalletType.HALF, false, false));
        assertThrows(DataAccessException.class, () -> s.receipts().receive(wh, r, specs));
        execute("ALTER TABLE pallet_movement DROP CHECK ck_test_no_in");

        // στη βάση: τίποτα από την παραλαβή· στη μνήμη: ξαναφορτώθηκε, ίδια με τη βάση
        assertEquals(0, count("SELECT COUNT(*) FROM pallet"));
        assertEquals(0, s.store().getPallets().size());
        Receipt again = s.store().findReceipt(r.getReceiptCode()).orElseThrow();
        assertEquals(ReceiptStatus.ANNOUNCED, again.getStatus());
        assertEquals(20, s.store().getPositions().stream().filter(p -> p.getPallet() == null).count());

        // και η επόμενη προσπάθεια πετυχαίνει κανονικά
        s.receipts().receive(s.store().findUser("warehouse").orElseThrow(), again, specs);
        assertEquals(2, count("SELECT COUNT(*) FROM pallet"));
    }

    private static int count(String sql) throws SQLException {
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Οι παλετοημέρες όπως τις υπολογίζει η όψη v_pallet_days της βάσης. */
    private static Map<YearMonth, Map<PalletType, Integer>> palletDaysFromView(int customerId) throws SQLException {
        Map<YearMonth, Map<PalletType, Integer>> result = new HashMap<>();
        String sql = "SELECT month, pallet_type, pallet_days FROM v_pallet_days WHERE customer_id = ?";
        try (Connection con = connect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.computeIfAbsent(YearMonth.parse(rs.getString("month")), k -> new EnumMap<>(PalletType.class))
                            .put(PalletType.valueOf(rs.getString("pallet_type")), rs.getInt("pallet_days"));
                }
            }
        }
        return result;
    }
}
