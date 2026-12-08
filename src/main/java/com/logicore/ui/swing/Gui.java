package com.logicore.ui.swing;

import com.logicore.service.BusinessRuleException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/** Βοηθητικές μέθοδοι για όλες τις οθόνες: μηνύματα, φόρμες, πίνακες. */
public final class Gui {

    /** Μορφή ημερομηνίας και ώρας στις οθόνες. */
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter SHORT_DATE_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private Gui() {
    }

    /**
     * Τρέχει μια ενέργεια. Αν ένα service αρνηθεί (κανόνας, ρόλος, λάθος τιμή),
     * δείχνει το μήνυμά του σε παράθυρο λάθους. Επιστρέφει true αν πέτυχε.
     */
    public static boolean run(Component parent, Runnable action) {
        try {
            action.run();
            return true;
        } catch (BusinessRuleException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "LogiCore", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Ελληνικά κείμενα στα κουμπιά των τυπικών παραθύρων (ΟΚ, Άκυρο, Ναι, Όχι). */
    public static void installGreekTexts() {
        javax.swing.UIManager.put("OptionPane.okButtonText", "ΟΚ");
        javax.swing.UIManager.put("OptionPane.cancelButtonText", "Άκυρο");
        javax.swing.UIManager.put("OptionPane.yesButtonText", "Ναι");
        javax.swing.UIManager.put("OptionPane.noButtonText", "Όχι");
    }

    /** Δείχνει μια φόρμα σε παράθυρο με ΟΚ / Άκυρο. Επιστρέφει true αν πατήθηκε ΟΚ. */
    public static boolean ask(Component parent, String title, JComponent form) {
        return JOptionPane.showConfirmDialog(parent, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "LogiCore", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Πίνακας με επιλογή μίας γραμμής, στο στυλ του θέματος, μέσα σε scroll. */
    public static JScrollPane scroll(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        Theme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Theme.WHITE);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    /** Πίνακας μέσα σε λευκή κάρτα με στρογγυλεμένες γωνίες. */
    public static JComponent table(JTable table) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), Theme.WHITE, 18);
        card.add(scroll(table), BorderLayout.CENTER);
        return card;
    }

    /** Λευκή κάρτα με τίτλο (στη θέση των παλιών TitledBorder). */
    public static RoundedPanel card(String title) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(6, 6), Theme.WHITE, 18);
        JLabel l = new JLabel(title);
        l.setFont(Theme.font(Font.BOLD, 16));
        l.setForeground(Theme.PRIMARY);
        card.add(l, BorderLayout.NORTH);
        return card;
    }

    /** Περιεχόμενο κάρτας κάτω από τον τίτλο της. */
    public static JPanel body(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    /** Τίτλος ενότητας, π.χ. «Πελάτες», λευκός πάνω στο μπλε φόντο. */
    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 24));
        l.setForeground(Theme.WHITE);
        l.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 16));
        return l;
    }

    /** Γραμμή κουμπιών στοιχισμένη αριστερά, χωρίς δικό της φόντο. */
    public static JPanel buttons(JButton... buttons) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 4));
        p.setOpaque(false);
        for (JButton b : buttons) {
            p.add(b);
        }
        return p;
    }

    /** Διαχωριστής δύο περιοχών χωρίς ορατή μπάρα, για να φαίνονται οι κάρτες στο μπλε φόντο. */
    public static JSplitPane split(int orientation, java.awt.Component a, java.awt.Component b, double weight) {
        JSplitPane s = new JSplitPane(orientation, a, b);
        s.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI() {
            @Override
            public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider() {
                return new javax.swing.plaf.basic.BasicSplitPaneDivider(this) {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public void paint(java.awt.Graphics g) {
                        // διάφανο: φαίνεται το φόντο
                    }
                };
            }
        });
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setOpaque(false);
        s.setDividerSize(14);
        s.setResizeWeight(weight);
        return s;
    }

    /**
     * Φόρμα δύο στηλών: ετικέτα αριστερά, πεδίο δεξιά.
     * Τα ορίσματα δίνονται ανά ζεύγη: "Επωνυμία:", πεδίο, "ΑΦΜ:", πεδίο, ...
     */
    public static JPanel form(Object... labelsAndFields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(new JLabel(String.valueOf(labelsAndFields[i])), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add((JComponent) labelsAndFields[i + 1], c);
        }
        return p;
    }

    /** Ναι/Όχι ως κείμενο για τους πίνακες. */
    public static String yesNo(boolean value) {
        return value ? "Ναι" : "Όχι";
    }

    public static String nvl(Object value) {
        return value == null ? "-" : String.valueOf(value);
    }
}
