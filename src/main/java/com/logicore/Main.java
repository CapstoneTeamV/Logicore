package com.logicore;

import com.logicore.service.DataStore;
import com.logicore.service.DemoData;
import com.logicore.ui.ConsoleApp;
import com.logicore.ui.ConsoleInput;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Σημείο εκκίνησης του LogiCore 3PL. Πρώτη φάση: εφαρμογή στο terminal.
 *
 * <p>Φορτώνει τα αρχικά δεδομένα ({@link DemoData}) και ξεκινά το {@link ConsoleApp}.
 * Χρήστες για δοκιμή (κωδικός 1234): admin, clerk, warehouse, manager.
 * Στη δεύτερη φάση το Swing GUI θα ξεκινά από εδώ με τα ίδια services.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Scanner in = new Scanner(System.in, StandardCharsets.UTF_8);
        DataStore store = DemoData.create();
        out.println("Χρήστες δοκιμής (κωδικός " + DemoData.DEMO_PASSWORD + "): admin, clerk, warehouse, manager");
        new ConsoleApp(store, new ConsoleInput(in, out), out).run();
    }
}
