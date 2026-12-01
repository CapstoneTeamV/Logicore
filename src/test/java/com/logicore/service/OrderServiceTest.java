package com.logicore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.logicore.model.Customer;
import com.logicore.model.Order;
import com.logicore.model.Truck;
import com.logicore.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private OrderService service;
    private User clerk;

    @BeforeEach
    void setUp() {
        service = new OrderService();
        service.addCustomer(new Customer("HOMEMARKT", "Home Markt", "094000001"));
        service.addTruck(new Truck("ΙΚΥ-1234", Truck.Type.LARGE));
        clerk = new User("clerk", "Υπάλληλος", "1234", User.Role.CLERK);
    }

    @Test
    void createsOrdersWithSequentialCodes() {
        assertEquals("ORD-1", service.createOrder("HOMEMARKT", 10, 5, clerk).getOrderCode());
        assertEquals("ORD-2", service.createOrder("homemarkt", 11, 3, clerk).getOrderCode());
        assertEquals(2, service.getOrders().size());
    }

    @Test
    void unknownCustomerIsRejectedAndListUnchanged() {
        assertThrows(IllegalArgumentException.class, () -> service.createOrder("NOPE", 10, 5, clerk));
        assertEquals(0, service.getOrders().size());
    }

    @Test
    void assignTruckAndFindByStatus() {
        service.createOrder("HOMEMARKT", 10, 5, clerk);
        service.changeStatus("ORD-1", Order.Status.CHECKED);
        service.assignTruck("ORD-1", "ΙΚΥ-1234");
        assertEquals(1, service.findByStatus(Order.Status.TO_LOAD).size());
        assertThrows(IllegalArgumentException.class, () -> service.assignTruck("ORD-1", "XXX-0000"));
    }

    @Test
    void cancelAndDuplicates() {
        service.createOrder("HOMEMARKT", 10, 5, clerk);
        service.cancelOrder("ORD-1");
        assertEquals(Order.Status.CANCELLED, service.findOrder("ORD-1").getStatus());
        assertThrows(IllegalArgumentException.class, () -> service.cancelOrder("ORD-9"));
        assertThrows(IllegalArgumentException.class,
                () -> service.addCustomer(new Customer("HOMEMARKT", "Άλλος", "094000009")));
    }
}
