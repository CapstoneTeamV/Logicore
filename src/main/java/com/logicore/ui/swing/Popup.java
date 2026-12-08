package com.logicore.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;

/**
 * Τα pop-ups της εφαρμογής στο ύφος του θέματος: φόρμες, μηνύματα, λάθη και επιβεβαιώσεις.
 * Όσο είναι ανοιχτό, η οθόνη από την οποία άνοιξε γκριζάρεται ({@link DimGlassPane}).
 */
public final class Popup {

    /** Είδος pop-up: ορίζει το χρώμα της κεφαλίδας και τα κουμπιά. */
    public enum Kind {
        FORM(Theme.PRIMARY),
        QUESTION(Theme.PRIMARY),
        INFO(Theme.ACCENT),
        ERROR(Theme.DANGER);

        private final Color color;

        Kind(Color color) {
            this.color = color;
        }
    }

    private Popup() {
    }

    /** Φόρμα με ΟΚ / Άκυρο. Επιστρέφει true αν πατήθηκε ΟΚ. */
    public static boolean form(Component parent, String title, JComponent form) {
        return show(parent, title, form, Kind.FORM, "ΟΚ", "Άκυρο");
    }

    /** Ερώτηση Ναι / Όχι, π.χ. πριν από μια ακύρωση. */
    public static boolean confirm(Component parent, String title, String text) {
        return show(parent, title, message(text), Kind.QUESTION, "Ναι", "Όχι");
    }

    public static void info(Component parent, String text) {
        show(parent, "Ολοκληρώθηκε", message(text), Kind.INFO, "ΟΚ", null);
    }

    public static void error(Component parent, String text) {
        show(parent, "Δεν έγινε η ενέργεια", message(text), Kind.ERROR, "ΟΚ", null);
    }

    /** Κείμενο μηνύματος (πολλές γραμμές με \n). */
    public static JComponent message(String text) {
        String html = "<html><div style='width:360px'>" + text.replace("&", "&amp;").replace("<", "&lt;")
                .replace("\n", "<br>") + "</div></html>";
        JLabel l = new JLabel(html);
        l.setFont(Theme.font(Font.PLAIN, 15));
        l.setForeground(Theme.TEXT);
        return l;
    }

    /**
     * Το περιεχόμενο ενός pop-up: χρωματιστή κεφαλίδα με τίτλο, το σώμα και τα κουμπιά.
     * Χωριστή μέθοδος ώστε να χρησιμοποιείται και για τα mockups.
     */
    public static JPanel content(String title, JComponent body, Kind kind, JButton ok, JButton cancel) {
        JLabel header = new JLabel(title);
        header.setOpaque(true);
        header.setBackground(kind.color);
        header.setForeground(Theme.WHITE);
        header.setFont(Theme.font(Font.BOLD, 17));
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Theme.WHITE);
        center.setBorder(BorderFactory.createEmptyBorder(18, 22, 8, 22));
        center.add(body, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(Theme.WHITE);
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 22, 18, 22));
        if (cancel != null) {
            buttons.add(cancel);
        }
        buttons.add(ok);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.WHITE);
        root.setBorder(BorderFactory.createLineBorder(kind.color.darker(), 1));
        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        return root;
    }

    /** Κουμπί επιβεβαίωσης στο χρώμα του είδους (πράσινο, ή κόκκινο για λάθος). */
    public static JButton okButton(Kind kind, String text) {
        JButton ok = Theme.accentButton(text);
        if (kind == Kind.ERROR) {
            ok.setBackground(Theme.DANGER);
        }
        return ok;
    }

    private static boolean show(Component parent, String title, JComponent body, Kind kind, String okText,
                                String cancelText) {
        Window owner = parent == null ? null
                : parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        boolean[] result = {false};
        JButton ok = okButton(kind, okText);
        ok.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        JButton cancel = null;
        if (cancelText != null) {
            cancel = Theme.lightButton(cancelText);
            cancel.addActionListener(e -> dialog.dispose());
        }
        dialog.setContentPane(content(title, body, kind, ok, cancel));
        dialog.getRootPane().setDefaultButton(ok);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);

        Component oldGlass = null;
        if (owner instanceof RootPaneContainer) {
            RootPaneContainer rpc = (RootPaneContainer) owner;
            oldGlass = rpc.getGlassPane();
            rpc.setGlassPane(new DimGlassPane());
            rpc.getGlassPane().setVisible(true);
        }
        try {
            dialog.setVisible(true);   // περιμένει μέχρι να κλείσει
        } finally {
            if (owner instanceof RootPaneContainer) {
                ((RootPaneContainer) owner).setGlassPane(oldGlass);
                oldGlass.setVisible(false);
            }
        }
        return result[0];
    }
}
