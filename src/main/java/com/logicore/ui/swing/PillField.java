package com.logicore.ui.swing;

import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.text.JTextComponent;

/** Πεδία σε σχήμα pill με κείμενο-υπόδειξη, για την οθόνη σύνδεσης. */
public final class PillField {

    private PillField() {
    }

    public static JTextField text(String hint) {
        JTextField f = new JTextField(20) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                paintPill(this, g, hint);
                super.paintComponent(g);
            }
        };
        style(f);
        return f;
    }

    public static JPasswordField password(String hint) {
        JPasswordField f = new JPasswordField(20) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                paintPill(this, g, hint);
                super.paintComponent(g);
            }
        };
        style(f);
        return f;
    }

    private static void style(JTextField f) {
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        f.setHorizontalAlignment(SwingConstants.CENTER);
        f.setFont(Theme.font(Font.PLAIN, 18));
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.PRIMARY);
    }

    private static void paintPill(JTextComponent f, Graphics g, String hint) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int h = f.getHeight();
        g2.setColor(Theme.WHITE);
        g2.fillRoundRect(0, 0, f.getWidth() - 1, h - 1, h, h);
        if (f.hasFocus()) {
            g2.setColor(Theme.ACCENT);
            g2.drawRoundRect(1, 1, f.getWidth() - 3, h - 3, h - 2, h - 2);
        }
        if (f.getDocument().getLength() == 0) {
            g2.setFont(Theme.font(Font.BOLD, 18));
            g2.setColor(Theme.PRIMARY);
            int w = g2.getFontMetrics().stringWidth(hint);
            g2.drawString(hint, (f.getWidth() - w) / 2, (h + g2.getFontMetrics().getAscent()) / 2 - 3);
        }
        g2.dispose();
    }
}
