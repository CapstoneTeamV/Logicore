package com.logicore;

import com.logicore.db.LogicoreDatabase;
import com.logicore.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("== Καταχώρηση δεδομένων Logicore 3PL WMS ==");

        try (Scanner sc = new Scanner(System.in)) {
            String user = readText(sc, "Όνομα χρήστη MySQL (ή Enter για root): ", true);
            if (user.isEmpty()) {
                user = "root";
            }
            String pass = readText(sc, "Κωδικός MySQL: ", true);

            try (LogicoreDatabase db = new LogicoreDatabase("localhost", 3306, "logicore", user, pass)) {

                // 1. Εργαζόμενος & Αποθέτης
                User emp = new User();
                emp.setUserId(readInt(sc, "Id Εργαζομένου (1-4): ", 1, 4));

                Customer customer = new Customer();
                customer.setCustomerId(readInt(sc, "Id Αποθέτη (1-3): ", 1, 3));
                LDepositor depositor = customer.toLDepositor();

                // 2. Θέση Αποθήκης & Τύπος Θέσης
                LLocation loc = null;
                while (loc == null) {
                    String code = readText(sc, "Κωδικός Θέσης (π.χ. 1-01-01 έως 5-10-10): ", false);
                    loc = db.findLocationByCode(code);

                    if (loc == null) {
                        System.out.println("Η θέση δεν βρέθηκε στη βάση (έλεγξε τη μορφή 1-01-01).");
                    } else if (loc.getLLed() != null && loc.getLLed() == 0) {
                        System.out.println("Η θέση " + code + " είναι ήδη γεμάτη (L_Led = 0). Διάλεξε άλλη θέση.");
                        loc = null;
                    }
                }

                while (true) {
                    String locType = readText(sc, "loc_type (ADR/SENS ή Enter για NULL): ", true).toUpperCase();
                    if (locType.isEmpty()) {
                        loc.setLocType(null);
                        break;
                    } else if (locType.equals("ADR") || locType.equals("SENS")) {
                        loc.setLocType(locType);
                        break;
                    }
                    System.out.println("Λάθος τιμή. Γράψε ADR, SENS ή πάτα Enter.");
                }

                // 3. Είδος & Έλεγχος Χωρητικότητας
                LItem item = new LItem();
                item.setLocation(loc);
                item.setDepositor(depositor);
                item.setItemSscc(readText(sc, "Κωδικός SSCC: ", false));

                Integer led = loc.getLLed(); // null = άδεια, 1 = μισή (1 QU), 0 = γεμάτη
                while (true) {
                    String type = readText(sc, "Μονάδα μέτρησης Παλέτας (EUR/QU): ", false).toUpperCase();
                    if (!type.equals("EUR") && !type.equals("QU")) {
                        System.out.println("Γράψε μόνο EUR ή QU.");
                        continue;
                    }

                    if (led == null || (led == 1 && type.equals("QU"))) {
                        item.setItemPackTypeCode(type);
                        if (led == null && type.equals("QU")) {
                            loc.setLLed(1);
                        } else {
                            loc.setLLed(0);
                        }
                        break;
                    }
                    System.out.println("Η θέση " + loc.getLocCode() + " έχει ήδη μισή παλέτα και χωράει μόνο άλλη μισή.");
                }

                // 4. Φορτηγό
                LTruck truck = new LTruck();
                truck.setTrkId(readInt(sc, "Id Φορτηγού (1-3): ", 1, 3));

                // 5. Παραγγελία
                LOrder order = null;
                while (readYesNo(sc, "Θέλετε νέα παραγγελία; (yes/no): ")) {
                    order = new LOrder();
                    order.setItem(item);
                    order.setTruck(truck);
                    order.setLocation(loc);
                    order.setEmployee(emp);
                    order.setStatus(new LOrderStatus(readInt(sc, "Status Παραγγελίας (1-5, 5=Ακυρώθηκε): ", 1, 5)));
                    order.setOrdId(readOptionalInt(sc, "ID Παραγγελίας (Enter για αυτόματο): "));
                    order.setOrdCode(readText(sc, "Κωδικός Παραγγελίας (Enter για αυτόματο): ", true));

                    String ordDate = readText(sc, "Ημερομηνία Παραγγελίας (YYYY-MM-DD ή Enter για σήμερα): ", true);
                    if (ordDate.isEmpty()) {
                        order.setOrdOutputDate(null);
                    } else {
                        order.setOrdOutputDate(LocalDate.parse(ordDate));
                    }

                    order.setOrdQuantity(readInt(sc, "Ποσότητα Παραγγελίας (> 0): ", 1, Integer.MAX_VALUE));
                    System.out.println(order);
                }

                // 6. Παραλαβή
                LReceipt receipt = null;
                while (readYesNo(sc, "Θέλετε νέα παραλαβή; (yes/no): ")) {
                    receipt = new LReceipt();
                    receipt.setItem(item);
                    receipt.setTruck(truck);
                    receipt.setLocation(loc);
                    receipt.setEmployee(emp);
                    receipt.setStatus(new LReceiptStatus(readInt(sc, "Status Παραλαβής (1-3, 3=Ακυρώθηκε): ", 1, 3)));
                    receipt.setRctId(readOptionalInt(sc, "Id Παραλαβής (Enter για αυτόματο): "));
                    receipt.setRctCode(readText(sc, "Κωδικός Παραλαβής (Enter για αυτόματο): ", true));

                    String rctDate = readText(sc, "Ημερομηνία Παραλαβής (YYYY-MM-DD ή Enter για σήμερα): ", true);
                    if (rctDate.isEmpty()) {
                        receipt.setRctInputDate(null);
                    } else {
                        receipt.setRctInputDate(LocalDate.parse(rctDate));
                    }

                    receipt.setRctQuantity(readInt(sc, "Ποσότητα Παραλαβής (> 0): ", 1, Integer.MAX_VALUE));
                    System.out.println(receipt);
                }

                // 7. Αποθήκευση & Stored Procedure
                db.save(item, order, receipt);
                db.callElegxosStock(loc.getLocId(), item.getItemPackTypeCode());
                System.out.println("=== Τα δεδομένα καταχωρήθηκαν (item_id = " + item.getItemId()
                        + ", L_Led θέσης = " + loc.getLLed() + ") ===");
            }
        } catch (SQLException e) {
            System.out.println("Αποτυχία σύνδεσης ή αποθήκευσης: " + e.getMessage());
        }
    }

    // Διαβάζει κείμενο (αν allowEmpty = false, δεν δέχεται σκέτο Enter)
    private static String readText(Scanner sc, String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (allowEmpty || !input.isEmpty()) {
                return input;
            }
            System.out.println("Το πεδίο δεν μπορεί να είναι κενό.");
        }
    }

    // Διαβάζει ακέραιο αριθμό ανάμεσα σε min και max
    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(sc.nextLine().trim());
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.println("Δώσε αριθμό από " + min + " έως " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Παρακαλώ γράψε έγκυρο αριθμό.");
            }
        }
    }

    // Διαβάζει προαιρετικό ID (αν πατηθεί Enter επιστρέφει 0)
    private static int readOptionalInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) {
                return 0;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Παρακαλώ γράψε αριθμό ή πάτα Enter.");
            }
        }
    }

    // Επιστρέφει true για "yes" και false για "no"
    private static boolean readYesNo(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String ans = sc.nextLine().trim();
            if (ans.equalsIgnoreCase("yes")) return true;
            if (ans.equalsIgnoreCase("no")) return false;
            System.out.println("Γράψε yes ή no.");
        }
    }
}