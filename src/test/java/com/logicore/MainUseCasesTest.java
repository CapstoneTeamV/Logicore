package com.logicore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.logicore.model.Customer;
import com.logicore.model.Order;
import com.logicore.model.Truck;
import com.logicore.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests για τα use cases της Main (οι ArrayList είναι μέσα στη Main). */
class MainUseCasesTest {

    private User clerk;

    @BeforeEach
    void setUp() {
        Main.reset();
        Main.addCustomer(new Customer("HOMEMARKT", "Home Markt", "094000001"));
        Main.addTruck(new Truck("ΙΚΥ-1234", Truck.Type.LARGE));
        clerk = new User("clerk", "Υπάλληλος", "1234", User.Role.CLERK);
    }

    @Test
    void createsOrdersWithSequentialCodes() {
        assertEquals("ORD-1", Main.createOrder("HOMEMARKT", 10, 5, clerk).getOrderCode());
        assertEquals("ORD-2", Main.createOrder("homemarkt", 11, 3, clerk).getOrderCode());
        assertEquals(2, Main.orderCount());
    }

    @Test
    void unknownCustomerIsRejectedAndListUnchanged() {
        assertThrows(IllegalArgumentException.class, () -> Main.createOrder("NOPE", 10, 5, clerk));
        assertEquals(0, Main.orderCount());
    }

    @Test
    void assignTruckAndFindByStatus() {
        Main.createOrder("HOMEMARKT", 10, 5, clerk);
        Main.changeStatus("ORD-1", Order.Status.CHECKED);
        Main.assignTruck("ORD-1", "ΙΚΥ-1234");
        assertEquals(1, Main.findByStatus(Order.Status.TO_LOAD).size());
        assertThrows(IllegalArgumentException.class, () -> Main.assignTruck("ORD-1", "XXX-0000"));
    }

    @Test
    void cancelAndDuplicates() {
        Main.createOrder("HOMEMARKT", 10, 5, clerk);
        Main.cancelOrder("ORD-1");
        assertEquals(Order.Status.CANCELLED, Main.findOrder("ORD-1").getStatus());
        assertThrows(IllegalArgumentException.class, () -> Main.cancelOrder("ORD-9"));
        assertThrows(IllegalArgumentException.class,
                () -> Main.addCustomer(new Customer("HOMEMARKT", "Άλλος", "094000009")));
    }
}
