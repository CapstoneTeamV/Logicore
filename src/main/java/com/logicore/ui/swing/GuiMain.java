package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.DemoData;
import com.logicore.service.Services;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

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
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // μένει η προεπιλεγμένη εμφάνιση της Java
        }
        Gui.installGreekTexts();
        GuiMain app = new GuiMain(new Services(DemoData.create()));
        SwingUtilities.invokeLater(app::login);
    }

    /** Σύνδεση και μετά το κεντρικό παράθυρο. Μετά την αποσύνδεση ξαναβγαίνει η σύνδεση. */
    private void login() {
        User user = new LoginDialog(services.auth()).showDialog();
        if (user != null) {
            new MainFrame(services, user, this::login).setVisible(true);
        }
    }
}
