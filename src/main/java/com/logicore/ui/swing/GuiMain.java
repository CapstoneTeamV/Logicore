package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.DemoData;
import com.logicore.service.Services;
import javax.swing.SwingUtilities;

/**
 * Εκκίνηση του Swing GUI (2η φάση). Χρησιμοποιεί τα ίδια services με την κονσόλα.
 * Τρέχει με {@code mvn exec:java -Dexec.args=gui} ή απευθείας από αυτή την κλάση.
 */
public final class GuiMain {

    private final Services services;

    private GuiMain(Services services) {
        this.services = services;
    }

    public static void main(String[] args) {
        GuiMain app = new GuiMain(new Services(DemoData.create()));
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
