package com.logicore.ui.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Η εμφάνιση της εφαρμογής σε ένα σημείο: χρώματα, γραμματοσειρά Open Sans, logo
 * και κοινά στυλ για κουμπιά, πεδία και πίνακες.
 *
 * <p>Βασικό χρώμα #005587, accent #43B02A για όλα τα υπόλοιπα (κουμπιά ενεργειών, επιτυχία).
 */
public final class Theme {

    public static final Color PRIMARY = new Color(0x005587);
    public static final Color PRIMARY_DARK = new Color(0x00446C);
    public static final Color ACCENT = new Color(0x43B02A);
    public static final Color ACCENT_LIGHT = new Color(0xDCF0D6);
    public static final Color DANGER = new Color(0xD32F2F);
    public static final Color TEXT = new Color(0x1E2A33);
    public static final Color MUTED = new Color(0x6B7C88);
    public static final Color LINE = new Color(0xE3E9EE);
    public static final Color WHITE = Color.WHITE;

    /** Η οικογένεια γραμματοσειράς: Open Sans από τα resources, αλλιώς η προεπιλεγμένη sans-serif. */
    private static String family = Font.SANS_SERIF;

    private Theme() {
    }

    /** Εφαρμόζει το θέμα. Καλείται μία φορά, πριν φτιαχτεί οποιαδήποτε οθόνη. */
    public static void install() {
        loadFonts();
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (javax.swing.UnsupportedLookAndFeelException e) {
            // μένει η τρέχουσα εμφάνιση
        }
        FontUIResource base = new FontUIResource(font(Font.PLAIN, 14));
        List<Object> keys = new ArrayList<>(UIManager.getLookAndFeelDefaults().keySet());
        for (Object key : keys) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, base);
            }
        }
        UIManager.put("ButtonUI", PillButtonUI.class.getName());
        UIManager.put("ToggleButtonUI", PillButtonUI.class.getName());
        UIManager.put("Button.background", new ColorUIResource(ACCENT));
        UIManager.put("Button.foreground", new ColorUIResource(WHITE));
        UIManager.put("Button.font", new FontUIResource(font(Font.BOLD, 14)));
        UIManager.put("ToggleButton.font", new FontUIResource(font(Font.BOLD, 14)));
        UIManager.put("Panel.background", new ColorUIResource(WHITE));
        UIManager.put("OptionPane.background", new ColorUIResource(WHITE));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
        UIManager.put("Table.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("List.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("ComboBoxUI", "javax.swing.plaf.basic.BasicComboBoxUI");
        UIManager.put("ComboBox.border", new RoundedBorder(LINE, 8));
        UIManager.put("ComboBox.buttonBackground", new ColorUIResource(WHITE));
        UIManager.put("ComboBox.background", new ColorUIResource(WHITE));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("TextField.border", new RoundedBorder(LINE, 10));
        UIManager.put("PasswordField.border", new RoundedBorder(LINE, 10));
        UIManager.put("ProgressBar.foreground", new ColorUIResource(ACCENT));
        UIManager.put("ProgressBar.background", new ColorUIResource(LINE));
        UIManager.put("ProgressBar.selectionForeground", new ColorUIResource(TEXT));
        UIManager.put("ProgressBar.selectionBackground", new ColorUIResource(TEXT));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPane.border", BorderFactory.createEmptyBorder());
        Gui.installGreekTexts();
    }

    /** Open Sans στο μέγεθος που ζητήθηκε (Font.PLAIN ή Font.BOLD). */
    public static Font font(int style, float size) {
        return new Font(family, style, Math.round(size)).deriveFont(style, size);
    }

    private static void loadFonts() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (String name : new String[] {"OpenSans-Regular", "OpenSans-SemiBold", "OpenSans-Bold"}) {
            try (InputStream in = Theme.class.getResourceAsStream("/fonts/" + name + ".ttf")) {
                if (in != null) {
                    Font f = Font.createFont(Font.TRUETYPE_FONT, in);
                    ge.registerFont(f);
                    family = f.getFamily();
                }
            } catch (IOException | FontFormatException e) {
                // μένει η sans-serif
            }
        }
    }

    /** Το logo LogiCORE (λευκό σε διάφανο φόντο) με το ζητούμενο πλάτος. */
    public static ImageIcon logo(int width, boolean withTagline) {
        URL url = Theme.class.getResource(withTagline ? "logo.png" : "logo_word.png");
        if (url == null) {
            return new ImageIcon();
        }
        ImageIcon icon = new ImageIcon(url);
        int height = icon.getIconHeight() * width / Math.max(1, icon.getIconWidth());
        return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    /** Κουμπί ενέργειας: πράσινο pill (accent). */
    public static JButton accentButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(WHITE);
        return b;
    }

    /** Δευτερεύον κουμπί: λευκό pill με μπλε κείμενο. */
    public static JButton lightButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(WHITE);
        b.setForeground(PRIMARY);
        return b;
    }

    /** Πίνακας χωρίς γραμμές πλέγματος, με ψηλές γραμμές και χρωματιστή στήλη «Κατάσταση». */
    public static void styleTable(JTable table) {
        table.setShowGrid(false);
        table.setIntercellSpacing(new java.awt.Dimension(0, 0));
        table.setRowHeight(30);
        table.setBackground(WHITE);
        table.setForeground(TEXT);
        table.getTableHeader().setBackground(WHITE);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, LINE));
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setFont(font(Font.BOLD, 14));
        header.setForeground(PRIMARY);
        header.setBackground(WHITE);
        header.setHorizontalAlignment(SwingConstants.LEFT);
        header.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        table.getTableHeader().setDefaultRenderer((t, value, sel, focus, row, col) -> {
            JLabel l = (JLabel) header.getTableCellRendererComponent(t, value, false, false, row, col);
            l.setFont(font(Font.BOLD, 14));
            l.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            return l;
        });
        table.setDefaultRenderer(Object.class, new StatusRenderer());
        table.setDefaultRenderer(Number.class, new StatusRenderer());
    }

    /** Γραμμές με περιθώριο και χρώμα ανά κατάσταση: κόκκινο για ακύρωση, πράσινο για ολοκλήρωση. */
    private static final class StatusRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
                                                       int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(font(Font.PLAIN, 14));
            setForeground(TEXT);
            String text = value == null ? "" : value.toString();
            if (text.startsWith("Ακυρώθηκε") || text.startsWith("Δεν παραδόθηκε")) {
                setForeground(DANGER);
                setFont(font(Font.BOLD, 14));
            } else if (text.equals("Παραδόθηκε") || text.equals("Παραλήφθηκε")) {
                setForeground(ACCENT);
                setFont(font(Font.BOLD, 14));
            }
            if (!selected) {
                setBackground(row % 2 == 0 ? WHITE : new Color(0xF5F8FA));
            }
            return this;
        }
    }
}
