package com.logicore.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderTest {

    private Customer customer;
    private User clerk;
    private Truck truck;

    @BeforeEach
    void setUp() {
        customer = new Customer("HOMEMARKT", "Home Markt", "094000001");
        clerk = new User("clerk", "Υπάλληλος", "1234", User.Role.CLERK);
        truck = new Truck("iky-1234", Truck.Type.LARGE);
    }

    @Test
    void newOrderStartsInProgress() {
        Order o = new Order("ORD-1", customer, 10, 5, clerk);
        assertEquals(Order.Status.IN_PROGRESS, o.getStatus());
        assertEquals(1, o.getStatus().getDbId());
    }

    @Test
    void rejectsZeroQuantityAndInactiveCustomer() {
        assertThrows(IllegalArgumentException.class, () -> new Order("ORD-1", customer, 10, 0, clerk));
        customer.deactivate();
        assertThrows(IllegalArgumentException.class, () -> new Order("ORD-1", customer, 10, 5, clerk));
    }

    @Test
    void fullLifecycleWithTruck() {
        Order o = new Order("ORD-1", customer, 10, 5, clerk);
        o.changeStatus(Order.Status.CHECKED);
        o.assignTruck(truck);
        assertEquals(Order.Status.TO_LOAD, o.getStatus());
        assertSame(truck, o.getTruck());
        o.changeStatus(Order.Status.COMPLETED);
        assertEquals(Order.Status.COMPLETED, o.getStatus());
    }

    @Test
    void truckOnlyAfterCheck() {
        Order o = new Order("ORD-1", customer, 10, 5, clerk);
        assertThrows(IllegalStateException.class, () -> o.assignTruck(truck));
    }

    @Test
    void cancelledOrderIsFinal() {
        Order o = new Order("ORD-1", customer, 10, 5, clerk);
        o.changeStatus(Order.Status.CANCELLED);
        assertThrows(IllegalStateException.class, () -> o.changeStatus(Order.Status.CHECKED));
    }
}
