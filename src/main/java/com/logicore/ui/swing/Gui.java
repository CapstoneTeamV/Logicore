package com.logicore.ui.swing;

import com.logicore.service.BusinessRuleException;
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

    /** Πίνακας με επιλογή μίας γραμμής, μέσα σε scroll. */
    public static JScrollPane table(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(table);
    }

    /** Τίτλος ενότητας, π.χ. «Πελάτες». */
    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 18f));
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return l;
    }

    /** Γραμμή κουμπιών στοιχισμένη αριστερά. */
    public static JPanel buttons(JButton... buttons) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 6));
        for (JButton b : buttons) {
            p.add(b);
        }
        return p;
    }

    /**
     * Φόρμα δύο στηλών: ετικέτα αριστερά, πεδίο δεξιά.
     * Τα ορίσματα δίνονται ανά ζεύγη: "Επωνυμία:", πεδίο, "ΑΦΜ:", πεδίο, ...
     */
    public static JPanel form(Object... labelsAndFields) {
        JPanel p = new JPanel(new GridBagLayout());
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
