package org.example.cocktailcraft.view.profile;

import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.example.cocktailcraft.view.style.TextIcon;
import org.example.cocktailcraft.view.style.Theme;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

/** Renders a profile list entry (a favourite cocktail or a custom recipe) as a rounded row card. */
final class ProfileListRenderer extends DefaultListCellRenderer {
    private static final int GAP = 4;
    private final String hint;
    private final Font hintFont;
    private final TextIcon markerIcon;
    private boolean selected;

    ProfileListRenderer(String marker, String hint) {
        this.hint = hint;
        putClientProperty("html.disable", Boolean.TRUE);
        setFont(Theme.font(this, Font.BOLD, 15f));
        hintFont = Theme.font(this, Font.PLAIN, 12f);
        markerIcon = new TextIcon(marker, Theme.font(this, Font.BOLD, 16f), Theme.ACCENT_DARK);
        setIconTextGap(12);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(GAP + 12, GAP + 18, GAP + 12, GAP + 18));
    }

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                  boolean isSelected, boolean hasFocus) {
        Object text = value instanceof ProfileRecipeSummary
                ? ((ProfileRecipeSummary) value).getRecipeName() : value;
        super.getListCellRendererComponent(list, text, index, isSelected, false);
        selected = isSelected;
        setIcon(markerIcon);
        setOpaque(false);
        setBackground(Theme.BACKGROUND);
        setForeground(Theme.TEXT);
        setBorder(BorderFactory.createEmptyBorder(GAP + 12, GAP + 18, GAP + 12, GAP + 18));
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Theme.BACKGROUND);
        g.fillRect(0, 0, getWidth(), getHeight());
        int width = getWidth() - GAP * 2 - 1;
        int height = getHeight() - GAP * 2 - 1;
        g.setColor(Theme.CARD);
        g.fillRoundRect(GAP, GAP, width, height, 14, 14);
        g.setColor(selected ? Theme.ACCENT : Theme.CARD_BORDER);
        g.setStroke(new BasicStroke(selected ? 2.5f : 1f));
        g.drawRoundRect(GAP, GAP, width, height, 14, 14);
        g.setFont(hintFont);
        g.setColor(Theme.MUTED);
        FontMetrics metrics = g.getFontMetrics();
        String text = hint + "  \u203A";
        g.drawString(text, getWidth() - GAP - 18 - metrics.stringWidth(text),
                (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
        g.dispose();
        super.paintComponent(graphics);
    }
}
