package com.logicore.ui.swing;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Πάνελ με στρογγυλεμένες γωνίες (λευκές «κάρτες» πάνω στο μπλε φόντο). */
public class RoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int radius;

    public RoundedPanel(LayoutManager layout, Color background, int radius) {
        super(layout);
        this.radius = radius;
        setBackground(background);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(radius / 2, radius / 2, radius / 2, radius / 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius * 2, radius * 2);
        g2.dispose();
        super.paintComponent(g);
    }
}
