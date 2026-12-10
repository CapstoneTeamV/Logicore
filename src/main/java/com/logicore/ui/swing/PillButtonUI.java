package com.logicore.ui.swing;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Κουμπιά σε σχήμα pill (στρογγυλεμένες άκρες). Ισχύει για όλα τα κουμπιά της εφαρμογής,
 * και για τα ΟΚ / Άκυρο των παραθύρων. Το χρώμα είναι το background του κουμπιού.
 */
public class PillButtonUI extends BasicButtonUI {

    private static final PillButtonUI INSTANCE = new PillButtonUI();

    /** Το καλεί το Swing μέσω UIManager ("ButtonUI"). */
    public static ComponentUI createUI(JComponent c) {
        return INSTANCE;
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        AbstractButton b = (AbstractButton) c;
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setRolloverEnabled(true);
        b.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color bg = b.getBackground();
        if (b.getModel().isPressed()) {
            bg = bg.darker();
        } else if (b.getModel().isRollover()) {
            bg = blend(bg, Color.WHITE, 0.12f);
        }
        if (!b.isEnabled()) {
            bg = blend(bg, Color.WHITE, 0.5f);
        }
        int h = c.getHeight();
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, h - 1, h, h);
        if (Color.WHITE.equals(b.getBackground())) {
            g2.setColor(b.getForeground());
            g2.drawRoundRect(1, 1, c.getWidth() - 3, h - 3, h - 2, h - 2);
        }
        g2.dispose();
        super.paint(g, c);
    }

    private static Color blend(Color a, Color b, float t) {
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
}
