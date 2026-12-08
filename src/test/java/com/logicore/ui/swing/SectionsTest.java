package com.logicore.ui.swing;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.logicore.model.Customer;
import com.logicore.model.OrderStatus;
import com.logicore.model.PalletType;
import com.logicore.model.Receipt;
import com.logicore.model.User;
import com.logicore.service.DemoData;
import com.logicore.service.PalletSpec;
import com.logicore.service.Services;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Οι οθόνες του Swing χτίζονται και γεμίζουν από τα services χωρίς να ανοίξει παράθυρο
 * (τρέχει και στο CI, όπου δεν υπάρχει οθόνη).
 */
class SectionsTest {

    private Services withData() {
        Services s = new Services(DemoData.create());
        User clerk = s.store().findUser("clerk").orElseThrow();
        User wh = s.store().findUser("warehouse").orElseThrow();
        Customer c = s.store().findCustomer(1001).orElseThrow();
        Receipt r = s.receipts().announce(clerk, c, 2);
        s.receipts().receive(wh, r, List.of(new PalletSpec(PalletType.STANDARD, false, false),
                new PalletSpec(PalletType.HALF, true, false)));
        s.orders().create(clerk, c, "54625", "Εγνατίας 1", LocalDate.now(), List.of(s.store().getPallets().get(0)));
        return s;
    }

    @Test
    void everySectionBuildsAndRefreshesForEveryRole() {
        Services s = withData();
        for (User u : s.store().getUsers()) {
            assertDoesNotThrow(() -> {
                for (Section sec : List.of(new CustomersSection(s, u), new ReceiptsSection(s, u), new OrdersSection(s, u),
                        new WarehouseSection(s, u), new TrucksSection(s, u), new UsersSection(s, u))) {
                    sec.refresh();
                }
            });
        }
    }

    @Test
    void formsShowOnlyWhatTheRulesAllow() {
        Services s = withData();
        User clerk = s.store().findUser("clerk").orElseThrow();
        User wh = s.store().findUser("warehouse").orElseThrow();
        var order = s.store().getOrders().get(0);

        // Υπάλληλος: από «Καταχωρίστηκε» δεν έχει καμία αλλαγή, ο Αποθηκάριος έχει δύο (Σε διεκπεραίωση, Ακύρωση)
        assertEquals(0, new OrdersSection.StatusForm(order, clerk).options.getItemCount());
        assertEquals(2, new OrdersSection.StatusForm(order, wh).options.getItemCount());
        assertEquals(OrderStatus.IN_PROCESS, new OrdersSection.StatusForm(order, wh).options.getItemAt(0));

        // Νέα παραγγελία: μόνο η παλέτα που δεν είναι ήδη σε ανοιχτή παραγγελία
        OrdersSection.NewOrderForm form = new OrdersSection.NewOrderForm(s.store());
        assertEquals(1, form.freePallets.getSize());
        // Πελάτης χωρίς παλέτες στην αποθήκη: η λίστα είναι άδεια και το λέει
        form.customerBox.setSelectedIndex(1);
        assertEquals(0, form.freePallets.getSize());
        assertTrue(form.hint.getText().startsWith("Ο πελάτης δεν έχει"));

        // Παραλαβή: μία γραμμή για κάθε αναμενόμενη παλέτα
        Receipt r = s.receipts().announce(clerk, s.store().findCustomer(1002).orElseThrow(), 3);
        assertEquals(3, new ReceiptsSection.ReceiveForm(r).specs().size());
    }
}
