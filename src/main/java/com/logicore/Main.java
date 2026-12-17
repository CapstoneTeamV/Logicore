package com.logicore;

import com.logicore.dao.AppData;
import com.logicore.service.DataStore;
import com.logicore.service.DemoData;
import com.logicore.ui.ConsoleApp;
import com.logicore.ui.ConsoleInput;
import com.logicore.ui.swing.GuiMain;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Σημείο εκκίνησης του LogiCore 3PL.
 *
 * <p>Τα δεδομένα έρχονται από τη βάση MySQL αν υπάρχει {@code db.properties} (βλ. {@link AppData}),
 * αλλιώς από τη μνήμη με τα αρχικά δεδομένα ({@link DemoData}).
 * Χρήστες για δοκιμή (κωδικός 1234): admin, clerk, warehouse, manager.
 * <ul>
 *   <li>χωρίς όρισμα: εφαρμογή στο terminal ({@link ConsoleApp}),</li>
 *   <li>{@code gui}: το Swing GUI ({@code mvn exec:java -Dexec.args=gui}), με τα ίδια services,</li>
 *   <li>{@code --memory}: χωρίς βάση, ακόμη κι αν υπάρχει db.properties.</li>
 * </ul>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        boolean gui = Arrays.stream(args).anyMatch("gui"::equalsIgnoreCase);
        boolean useDatabase = Arrays.stream(args).noneMatch("--memory"::equalsIgnoreCase);
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        DataStore store = AppData.open(useDatabase, out);
        if (gui) {
            GuiMain.start(store);
            return;
        }
        Scanner in = new Scanner(System.in, StandardCharsets.UTF_8);
        out.println("Χρήστες δοκιμής (κωδικός " + DemoData.DEMO_PASSWORD + "): admin, clerk, warehouse, manager");
        new ConsoleApp(store, new ConsoleInput(in, out), out).run();
    }
}
