package com.logicore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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
import com.logicore.model.Zone;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Η κεντρική ροή: αναγγελία → παραλαβή → παραγγελία → φόρτωση → επιστροφή, με τους κανόνες των αποφάσεων. */
class OrderFlowTest {

    private DataStore store;
    private ReceiptService receipts;
    private OrderService orders;
    private User clerk;
    private User warehouse;
    private Customer home;
    private Customer electro;

    @BeforeEach
    void setUp() {
        store = DemoData.create();
        Clock clock = Clock.systemDefaultZone();
        receipts = new ReceiptService(store, clock);
        orders = new OrderService(store, clock);
        clerk = store.findUser("clerk").orElseThrow();
        warehouse = store.findUser("warehouse").orElseThrow();
        home = store.findCustomer("HOMEMARKT").orElseThrow();
        electro = store.findCustomer("ELECTRO").orElseThrow();
    }

    private List<Pallet> receive(Customer c, PalletSpec... specs) {
        Receipt r = receipts.announce(clerk, c, specs.length);
        return receipts.receive(warehouse, r, List.of(specs));
    }

    private CustomerOrder order(Customer c, List<Pallet> pallets) {
        return orders.create(clerk, c, "54625", "Εγνατίας 1, Θεσσαλονίκη", LocalDate.now(), pallets);
    }

    @Test
    void receivingPutsPalletsInTheRightZoneWithCodeAndMovement() {
        List<Pallet> ps = receive(home, new PalletSpec(PalletType.STANDARD, false, true),
                new PalletSpec(PalletType.HALF, false, false), new PalletSpec(PalletType.HALF, true, false));

        assertEquals(Zone.STANDARD, ps.get(0).getPosition().getZone());
        assertEquals(Zone.HALF, ps.get(1).getPosition().getZone());
        assertEquals(Zone.ADR, ps.get(2).getPosition().getZone());
        assertEquals("P00001", ps.get(0).getPalletCode());
        assertSame(ps.get(0), ps.get(0).getPosition().getPallet());     // αμφίδρομη σχέση
        assertEquals(ReceiptStatus.RECEIVED, ps.get(0).getReceipt().getStatus());
        assertEquals(3, store.getMovements().size());
        assertEquals(MovementKind.IN, store.getMovements().get(0).getKind());
    }

    @Test
    void onlyTheRightRoleCanAct() {
        Receipt r = receipts.announce(clerk, home, 1);
        List<PalletSpec> one = List.of(new PalletSpec(PalletType.STANDARD, false, false));
        assertThrows(BusinessRuleException.class, () -> receipts.receive(clerk, r, one));
        assertThrows(BusinessRuleException.class, () -> receipts.announce(warehouse, home, 1));
    }

    @Test
    void receiptCanBeCancelledOnlyBeforeReceiving() {
        Receipt r = receipts.announce(clerk, home, 1);
        receipts.cancel(clerk, r);
        assertEquals(ReceiptStatus.CANCELLED, r.getStatus());

        Pallet p = receive(home, new PalletSpec(PalletType.STANDARD, false, false)).get(0);
        assertThrows(IllegalStateException.class, () -> receipts.cancel(clerk, p.getReceipt()));
    }

    @Test
    void fullZoneIsRejectedWithoutPartialReceipt() {
        Receipt r = receipts.announce(clerk, home, 5);
        PalletSpec adr = new PalletSpec(PalletType.STANDARD, true, false);   // η ζώνη ADR έχει 4 θέσεις
        assertThrows(BusinessRuleException.class, () -> receipts.receive(warehouse, r, List.of(adr, adr, adr, adr, adr)));
        assertTrue(store.getPallets().isEmpty());
        assertEquals(ReceiptStatus.ANNOUNCED, r.getStatus());
    }

    @Test
    void orderKeepsObjectReferences() {
        List<Pallet> ps = receive(home, new PalletSpec(PalletType.STANDARD, false, false));
        CustomerOrder o = order(home, ps);

        assertSame(home, o.getCustomer());
        assertSame(clerk, o.getCreatedBy());
        assertEquals(OrderStatus.REGISTERED, o.getStatus());
        assertEquals(1, o.getHistory().size());
    }

    @Test
    void palletOfAnotherCustomerOrInAnotherOpenOrderIsRejected() {
        List<Pallet> ps = receive(home, new PalletSpec(PalletType.STANDARD, false, false));
        assertThrows(BusinessRuleException.class, () -> order(electro, ps));
        order(home, ps);
        assertThrows(BusinessRuleException.class, () -> order(home, ps));
    }

    @Test
    void fullFlowReleasesPositionOnLoadAndGivesNewOneOnReturn() {
        List<Pallet> ps = receive(home, new PalletSpec(PalletType.STANDARD, false, false));
        Pallet p = ps.get(0);
        CustomerOrder o = order(home, ps);
        Truck truck = store.findTruck("ΝΗΒ-5678").orElseThrow();

        orders.changeStatus(warehouse, o, OrderStatus.IN_PROCESS);
        orders.changeStatus(warehouse, o, OrderStatus.CHECKED);
        assertThrows(BusinessRuleException.class, () -> orders.changeStatus(warehouse, o, OrderStatus.LOADED));
        orders.assignTruck(warehouse, o, truck);
        orders.changeStatus(warehouse, o, OrderStatus.LOADED);
        assertNull(p.getPosition());                                  // Τ14
        assertFalse(store.getPositions().get(0).getPallet() != null);

        assertThrows(BusinessRuleException.class, () -> orders.cancel(warehouse, o));   // Τ18
        orders.changeStatus(warehouse, o, OrderStatus.IN_TRANSIT);
        assertThrows(BusinessRuleException.class, () -> orders.changeStatus(warehouse, o, OrderStatus.NOT_DELIVERED));
        orders.changeStatus(clerk, o, OrderStatus.NOT_DELIVERED);     // Τ21, Τ22
        assertNotNull(p.getPosition());
        assertEquals(MovementKind.RETURN, store.getMovements().get(store.getMovements().size() - 1).getKind());

        orders.changeStatus(warehouse, o, OrderStatus.IN_PROCESS);    // επαναδρομολόγηση
        assertNull(o.getTruck());
        assertEquals(7, o.getHistory().size());
    }

    @Test
    void truckCapacityCountsHalfAsHalf() {
        Truck small = store.findTruck("ΝΗΒ-5678").orElseThrow();      // 8 θέσεις
        PalletSpec st = new PalletSpec(PalletType.STANDARD, false, false);
        PalletSpec half = new PalletSpec(PalletType.HALF, false, false);
        CustomerOrder a = order(home, receive(home, st, st, st, st, st, st));
        CustomerOrder b = order(home, receive(home, half, half, half, half));   // 2 θέσεις
        CustomerOrder c = order(home, receive(home, st));
        for (CustomerOrder o : List.of(a, b, c)) {
            orders.changeStatus(warehouse, o, OrderStatus.IN_PROCESS);
        }
        orders.assignTruck(warehouse, a, small);
        orders.assignTruck(warehouse, b, small);                     // 6 + 2 = 8, χωράει
        assertThrows(BusinessRuleException.class, () -> orders.assignTruck(warehouse, c, small));
    }

    @Test
    void cancelledOrderFreesItsPallets() {
        List<Pallet> ps = receive(home, new PalletSpec(PalletType.STANDARD, false, false));
        CustomerOrder o = order(home, ps);
        orders.cancel(warehouse, o);
        assertEquals(OrderStatus.CANCELLED, o.getStatus());
        assertNotNull(order(home, ps));
    }
}
