package com.logicore.ui.swing;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import javax.swing.JComponent;

/**
 * Ημιδιάφανο γκρι στρώμα πάνω από την οθόνη, όσο είναι ανοιχτό ένα pop-up.
 * Δείχνει ότι η οθόνη από πίσω είναι ανενεργή και «τρώει» τα κλικ του ποντικιού.
 */
public class DimGlassPane extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final Color DIM = new Color(10, 20, 30, 120);

    public DimGlassPane() {
        setOpaque(false);
        MouseAdapter block = new MouseAdapter() { };
        addMouseListener(block);
        addMouseMotionListener(block);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(DIM);
        g.fillRect(0, 0, getWidth(), getHeight());
    }
}
