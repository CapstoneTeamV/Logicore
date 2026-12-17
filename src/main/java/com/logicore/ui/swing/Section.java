package com.logicore.ui.swing;

import com.logicore.model.User;
import com.logicore.service.Services;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Βάση για κάθε οθόνη του κεντρικού παραθύρου (Πελάτες, Παραλαβές, ...).
 * Αντιστοιχεί σε ένα υπομενού της κονσόλας: τα κουμπιά της είναι οι επιλογές του υπομενού.
 */
public abstract class Section extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final transient Services services;
    protected final transient User user;
    private final JPanel header = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

    protected Section(Services services, User user, String title) {
        super(new BorderLayout(8, 8));
        this.services = services;
        this.user = user;
        setBackground(Theme.PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));
        header.setOpaque(false);
        header.add(Gui.title(title));
        add(header, BorderLayout.NORTH);
    }

    /** Τα κουμπιά ενεργειών της οθόνης (οι επιλογές του υπομενού), δίπλα στον τίτλο. */
    protected void actions(JButton... buttons) {
        for (JButton b : buttons) {
            header.add(b);
        }
    }

    /** Ξαναδιαβάζει τα δεδομένα και ενημερώνει τους πίνακες. Καλείται κάθε φορά που ανοίγει η οθόνη. */
    public abstract void refresh();

    /** Κουμπί που φαίνεται μόνο αν ο χρήστης έχει έναν από τους ρόλους (Τ23). */
    protected JButton button(String text, Runnable action, User.Role... roles) {
        JButton b = Theme.accentButton(text);
        boolean allowed = roles.length == 0;
        for (User.Role r : roles) {
            allowed |= user.hasRole(r);
        }
        b.setVisible(allowed);
        b.addActionListener(e -> {
            Gui.run(this, action);
            refresh();      // και μετά από αποτυχία: τα δεδομένα μπορεί να ξαναφορτώθηκαν από τη βάση
        });
        return b;
    }
}
