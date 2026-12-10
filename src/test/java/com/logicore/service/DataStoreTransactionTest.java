package com.logicore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.OrderStatus;
import com.logicore.model.PalletType;
import com.logicore.model.Receipt;
import com.logicore.model.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Ο κύκλος των συναλλαγών του DataStore, με ψεύτικη αποθήκευση στη θέση της βάσης:
 * τι γράφεται, πότε γίνεται commit/rollback και ότι μετά από σφάλμα της βάσης η μνήμη ξαναφορτώνεται.
 */
class DataStoreTransactionTest {

    /** Καταγράφει τις κλήσεις· μπορεί να «σπάσει» στην ενημέρωση παραγγελίας. */
    private static final class RecordingPersistence implements Persistence {
        final List<String> calls = new ArrayList<>();
        boolean failOnOrderUpdate;
        DataStore source;            // από εδώ «ξαναφορτώνει», σαν να ήταν η βάση

        @Override
        public void loadInto(DataStore store) {
            calls.add("load");
            if (source != null) {
                source.getUsers().forEach(store::add);
            }
        }

        @Override
        public void update(CustomerOrder o) {
            calls.add("update order " + o.getStatus().name());
            if (failOnOrderUpdate) {
                throw new DataAccessException("η βάση δεν απαντά", null);
            }
        }

        @Override
        public void update(Receipt r) {
            calls.add("update receipt " + r.getStatus().name());
        }

        @Override
        public void begin() {
            calls.add("begin");
        }

        @Override
        public void commit() {
            calls.add("commit");
        }

        @Override
        public void rollback() {
            calls.add("rollback");
        }
    }

    private Services services(RecordingPersistence p) {
        DataStore demo = DemoData.create();
        p.source = demo;
        DataStore store = DataStore.open(p);       // φορτώνει τους χρήστες από την «βάση»
        demo.getCustomers().forEach(c -> store.add(new Customer(c.getName(), c.getVatNumber())));
        demo.getPositions().forEach(store::add);
        demo.getTrucks().forEach(store::add);
        return new Services(store);
    }

    @Test
    void successfulActionIsCommittedOnce() {
        RecordingPersistence p = new RecordingPersistence();
        Services s = services(p);
        User clerk = s.store().findUser("clerk").orElseThrow();
        Receipt r = s.receipts().announce(clerk, s.store().getCustomers().get(0), 1);
        p.calls.clear();
        s.receipts().cancel(clerk, r);
        assertEquals(List.of("begin", "update receipt CANCELLED", "commit"), p.calls);
    }

    @Test
    void databaseFailureRollsBackAndReloads() {
        RecordingPersistence p = new RecordingPersistence();
        Services s = services(p);
        User clerk = s.store().findUser("clerk").orElseThrow();
        User wh = s.store().findUser("warehouse").orElseThrow();
        Customer c = s.store().getCustomers().get(0);
        Receipt r = s.receipts().announce(clerk, c, 1);
        s.receipts().receive(wh, r, List.of(new PalletSpec(PalletType.STANDARD, false, false)));
        CustomerOrder o = s.orders().create(clerk, c, "54625", "Εγνατίας 1", LocalDate.now(),
                List.of(s.store().getPallets().get(0)));

        p.failOnOrderUpdate = true;
        p.calls.clear();
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> s.orders().changeStatus(wh, o, OrderStatus.IN_PROCESS));
        assertEquals("η βάση δεν απαντά", e.getMessage());
        assertEquals(List.of("begin", "update order IN_PROCESS", "rollback", "load"), p.calls);
        // μετά το ξαναφόρτωμα η μνήμη έχει ό,τι έχει η «βάση» (εδώ μόνο τους χρήστες)
        assertEquals(4, s.store().getUsers().size());
        assertEquals(0, s.store().getOrders().size());
    }

    @Test
    void nestedTransactionBelongsToTheOuterOne() {
        RecordingPersistence p = new RecordingPersistence();
        DataStore store = DataStore.open(p);
        p.calls.clear();
        Object result = store.transaction(() -> store.transaction(() -> "μέσα"));
        assertSame("μέσα", result);
        assertEquals(List.of("begin", "commit"), p.calls);
    }

    @Test
    void emptyStorageGetsTheDemoData() {
        DataStore store = DataStore.open(new RecordingPersistence());
        assertEquals(4, store.getUsers().size());
        assertEquals(2, store.getCustomers().size());
        assertEquals(20, store.getPositions().size());
    }
}
