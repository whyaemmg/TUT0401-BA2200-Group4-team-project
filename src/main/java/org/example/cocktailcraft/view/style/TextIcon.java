package org.example.cocktailcraft.view.style;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

/** Paints a short word in the owning component's colour, so a button can show a word beside its symbol. */
public final class TextIcon implements Icon {
    private final String text;
    private final Font font;
    private final int width;
    private final int height;
    private final Color color;

    public TextIcon(String text, Font font) {
        this(text, font, null);
    }

    /** Paints in the given colour, or in the owning component's foreground colour when it is null. */
    public TextIcon(String text, Font font, Color color) {
        this.text = text;
        this.color = color;
        this.font = font;
        Graphics2D scratch = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        FontMetrics metrics = scratch.getFontMetrics(font);
        width = metrics.stringWidth(text);
        height = metrics.getHeight();
        scratch.dispose();
    }

    public String getText() {
        return text;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(font);
        g.setColor(color == null ? component.getForeground() : color);
        g.drawString(text, x, y + g.getFontMetrics().getAscent());
        g.dispose();
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }
}
