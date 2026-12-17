package com.logicore.dao;

import com.logicore.service.DataAccessException;
import com.logicore.service.DataStore;
import com.logicore.service.DemoData;
import java.io.PrintStream;
import java.util.Optional;

/**
 * Από πού παίρνει τα δεδομένα η εφαρμογή (κονσόλα και Swing) στην εκκίνηση:
 * από τη βάση MySQL αν υπάρχει {@code db.properties}, αλλιώς από τη μνήμη με τα αρχικά δεδομένα.
 */
public final class AppData {

    private AppData() {
    }

    /**
     * Ανοίγει τα δεδομένα. Αν η σύνδεση στη βάση αποτύχει, γράφει τον λόγο και συνεχίζει στη μνήμη,
     * ώστε η εφαρμογή να τρέχει πάντα (π.χ. σε υπολογιστή χωρίς MySQL).
     *
     * @param useDatabase false για να αγνοηθεί η βάση (όρισμα {@code --memory})
     * @param log         πού γράφονται τα μηνύματα εκκίνησης
     */
    public static DataStore open(boolean useDatabase, PrintStream log) {
        if (!useDatabase) {
            log.println("Δεδομένα στη μνήμη (--memory): οι αλλαγές χάνονται στο κλείσιμο.");
            return DemoData.create();
        }
        try {
            Optional<Database> db = Database.fromConfig();
            if (db.isEmpty()) {
                log.println("Δεν βρέθηκε " + Database.FILE_NAME + ": δεδομένα στη μνήμη, οι αλλαγές χάνονται στο κλείσιμο.");
                return DemoData.create();
            }
            JdbcPersistence persistence = new JdbcPersistence(db.get());
            Runtime.getRuntime().addShutdownHook(new Thread(persistence::close));
            DataStore store = DataStore.open(persistence);
            log.println("Σύνδεση στη βάση " + db.get().getUrl());
            return store;
        } catch (DataAccessException e) {
            log.println(e.getMessage());
            log.println("Η εφαρμογή συνεχίζει με δεδομένα στη μνήμη.");
            return DemoData.create();
        }
    }
}
