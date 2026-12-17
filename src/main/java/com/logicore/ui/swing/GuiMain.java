package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.DataStore;
import com.logicore.service.Services;
import javax.swing.SwingUtilities;

/**
 * Εκκίνηση του Swing GUI. Χρησιμοποιεί τα ίδια services και τα ίδια δεδομένα (βάση ή μνήμη) με την κονσόλα.
 * Τρέχει με {@code mvn exec:java -Dexec.args=gui} ή απευθείας από αυτή την κλάση.
 */
public final class GuiMain {

    private final Services services;

    private GuiMain(Services services) {
        this.services = services;
    }

    /** Εκκίνηση μόνο του GUI, με τα δεδομένα από τη βάση ή τη μνήμη όπως η {@link com.logicore.Main}. */
    public static void main(String[] args) {
        com.logicore.Main.main(new String[] {"gui"});
    }

    /** Ξεκινά το GUI πάνω σε αυτά τα δεδομένα. */
    public static void start(DataStore store) {
        GuiMain app = new GuiMain(new Services(store));
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LogoSplash().showFor(1500, app::login);
        });
    }

    /** Σύνδεση και μετά το κεντρικό παράθυρο. Μετά την αποσύνδεση ξαναβγαίνει η σύνδεση. */
    private void login() {
        User user = new LoginDialog(services.auth()).showDialog();
        if (user != null) {
            new MainFrame(services, user, this::login).setVisible(true);
        }
    }
}
