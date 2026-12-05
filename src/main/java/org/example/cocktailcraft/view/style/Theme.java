package org.example.cocktailcraft.view.style;

import java.awt.Graphics;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import org.example.cocktailcraft.entity.Tags;

/** Shared colours, fonts and small component factories for the CocktailCraft look. */
public final class Theme {
    public static final Color BACKGROUND = new Color(0xFBF7F2);
    public static final Color CARD = Color.WHITE;
    public static final Color CARD_BORDER = new Color(0xECE4D8);
    public static final Color CONTROL_BORDER = new Color(0xDDD3C4);
    public static final Color TEXT = new Color(0x2B2622);
    public static final Color MUTED = new Color(0x8A7F73);
    public static final Color PRIMARY = new Color(0x2F4F4F);
    public static final Color PRIMARY_LIGHT = new Color(0x3F6A66);
    public static final Color SIDEBAR_TEXT = new Color(0xC4D4CD);
    public static final Color ACCENT = new Color(0xF4A259);
    public static final Color ACCENT_DARK = new Color(0xD9822B);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color SPIRIT_BACKGROUND = new Color(0xDFECEB);
    public static final Color SPIRIT_TEXT = PRIMARY;
    public static final Color FLAVOR_BACKGROUND = new Color(0xF8E1EA);
    public static final Color FLAVOR_TEXT = new Color(0xA23D63);
    public static final Color FLAVOR_SELECTED = new Color(0xC2557A);

    private static final String STYLE = "FlatLaf.style";

    private Theme() {
    }

    /** Installs the FlatLaf look and the shared palette. Call before any window is created. */
    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.borderColor", CONTROL_BORDER);
        UIManager.put("Button.borderColor", CONTROL_BORDER);
        UIManager.put("Button.default.background", PRIMARY);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("TabbedPane.selectedBackground", BACKGROUND);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.inactiveUnderlineColor", ACCENT);
        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("Table.selectionBackground", SPIRIT_BACKGROUND);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", CARD_BORDER);
        UIManager.put("TableHeader.background", BACKGROUND);
    }

    public static String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    public static Font font(Component component, int style, float size) {
        Font base = component.getFont() == null ? UIManager.getFont("Label.font") : component.getFont();
        return base.deriveFont(style, size);
    }

    /** A small rounded tag such as a base spirit, a flavour or an ABV badge. */
    public static JLabel chip(String text, Color background, Color foreground) {
        JLabel chip = new JLabel(text);
        chip.putClientProperty("html.disable", Boolean.TRUE);
        styleChip(chip, background, foreground);
        return chip;
    }

    public static void styleChip(JLabel chip, Color background, Color foreground) {
        chip.setOpaque(true);
        chip.setBackground(background);
        chip.setForeground(foreground);
        chip.setFont(font(chip, Font.BOLD, 12f));
        chip.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        chip.putClientProperty(STYLE, "arc: 999");
    }

    public static Color alcoholColor(Tags.AlcoholRange range) {
        switch (range) {
            case LOW:
                return new Color(0x4A9D6F);
            case MEDIUM:
                return ACCENT_DARK;
            case HIGH:
                return DANGER;
            default:
                return new Color(0x9A8F83);
        }
    }

    /** Light background used behind a cocktail's glass icon, chosen by its first base spirit. */
    public static Color spiritTint(Tags.BaseSpirit spirit) {
        if (spirit == null) {
            return new Color(0xE5E0F4);
        }
        switch (spirit) {
            case GIN:
                return new Color(0xDCEEE4);
            case VODKA:
                return new Color(0xDDE8F6);
            case RUM:
                return new Color(0xFDE2C8);
            case TEQUILA:
                return new Color(0xFFF0C2);
            case WHISKEY:
                return new Color(0xF1E0CC);
            case BRANDY:
                return new Color(0xF6D6D6);
            default:
                return new Color(0xE5E0F4);
        }
    }

    /** A rounded pill that stays highlighted while selected, used for filter options. */
    public static void styleFilterChip(JToggleButton chip, Color selected) {
        chip.setFocusable(false);
        chip.setFont(font(chip, Font.PLAIN, 13f));
        chip.putClientProperty(STYLE, "arc: 999; margin: 3,12,3,12; focusWidth: 0; innerFocusWidth: 0;"
                + " background: #ffffff; foreground: " + hex(TEXT) + "; borderColor: " + hex(CONTROL_BORDER)
                + "; selectedBackground: " + hex(selected) + "; selectedForeground: #ffffff");
    }

    public static void stylePrimary(JButton button) {
        button.setFont(font(button, Font.BOLD, 14f));
        button.putClientProperty(STYLE, "background: " + hex(PRIMARY) + "; foreground: #ffffff;"
                + " borderWidth: 0; focusWidth: 0; innerFocusWidth: 0; margin: 7,18,7,18;"
                + " hoverBackground: " + hex(PRIMARY_LIGHT) + "; pressedBackground: " + hex(PRIMARY_LIGHT));
    }

    public static void styleOutline(JButton button, Color color) {
        button.setFont(font(button, Font.BOLD, 13f));
        button.putClientProperty(STYLE, "background: #ffffff; foreground: " + hex(color)
                + "; borderColor: " + hex(color) + "; focusWidth: 0; innerFocusWidth: 0; margin: 6,16,6,16");
    }

    public static void styleLink(JButton button) {
        button.setFont(font(button, Font.BOLD, 13f));
        button.putClientProperty("JButton.buttonType", "borderless");
        button.putClientProperty(STYLE, "foreground: " + hex(PRIMARY) + "; focusWidth: 0; innerFocusWidth: 0");
    }

    /** Paints a white rounded card behind all of a container's children, padded on every side. */
    public static void paintCardBehind(Graphics graphics, Container container, int padding) {
        Rectangle area = null;
        for (Component child : container.getComponents()) {
            if (child.isVisible()) {
                area = area == null ? child.getBounds() : area.union(child.getBounds());
            }
        }
        if (area == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(CARD);
        g.fillRoundRect(area.x - padding, area.y - padding, area.width + padding * 2, area.height + padding * 2,
                20, 20);
        g.setColor(CARD_BORDER);
        g.drawRoundRect(area.x - padding, area.y - padding, area.width + padding * 2, area.height + padding * 2,
                20, 20);
        g.dispose();
    }

    /** Sets a placeholder hint shown while a text field is empty (FlatLaf only). */
    public static void placeholder(JComponent field, String text) {
        field.putClientProperty("JTextField.placeholderText", text);
    }
}
