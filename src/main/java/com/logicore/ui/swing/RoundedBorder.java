package com.logicore.ui.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.UIResource;

/** Στρογγυλεμένο περίγραμμα για τα πεδία κειμένου, με εσωτερικό περιθώριο. */
public class RoundedBorder extends AbstractBorder implements UIResource {

    private static final long serialVersionUID = 1L;

    private final Color color;
    private final int radius;

    public RoundedBorder(Color color, int radius) {
        this.color = color;
        this.radius = radius;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.hasFocus() ? Theme.ACCENT : color);
        g2.drawRoundRect(x, y, width - 1, height - 1, radius * 2, radius * 2);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(6, radius, 6, radius);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(6, radius, 6, radius);
        return insets;
    }
}
