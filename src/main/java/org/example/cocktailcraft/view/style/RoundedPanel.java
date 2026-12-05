package org.example.cocktailcraft.view.style;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** A white card with rounded corners and a thin border. */
public class RoundedPanel extends JPanel {
    private final int arc;
    private Color borderColor = Theme.CARD_BORDER;
    private int borderWidth = 1;

    public RoundedPanel(LayoutManager layout) {
        this(layout, 14, 18);
    }

    public RoundedPanel(LayoutManager layout, int arc, int padding) {
        super(layout);
        this.arc = arc;
        setOpaque(false);
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    public void setBorderColor(Color color, int width) {
        borderColor = color;
        borderWidth = width;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (borderWidth > 0) {
            g.setColor(borderColor);
            g.setStroke(new BasicStroke(borderWidth));
            int inset = borderWidth / 2;
            g.drawRoundRect(inset, inset, getWidth() - 1 - borderWidth, getHeight() - 1 - borderWidth, arc, arc);
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
