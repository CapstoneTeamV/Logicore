package com.logicore.ui.swing;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** Αρχική οθόνη με το logo, για λίγο πριν τη σύνδεση. */
public class LogoSplash extends JWindow {

    private static final long serialVersionUID = 1L;

    public LogoSplash() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.PRIMARY);
        p.add(new JLabel(Theme.logo(380, true), SwingConstants.CENTER), BorderLayout.CENTER);
        setContentPane(p);
        setSize(900, 520);
        setLocationRelativeTo(null);
    }

    /** Δείχνει την οθόνη για {@code millis} και μετά τρέχει το {@code next}. */
    public void showFor(int millis, Runnable next) {
        setVisible(true);
        Timer t = new Timer(millis, e -> {
            dispose();
            next.run();
        });
        t.setRepeats(false);
        t.start();
    }
}
