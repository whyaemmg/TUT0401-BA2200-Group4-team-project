package org.example.cocktailcraft.view.browse;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.style.GlassIcon;
import org.example.cocktailcraft.view.style.Theme;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;

/** Draws each search result as a card: glass icon, ABV badge, name, base spirits and flavour tags. */
public final class CocktailListCellRenderer extends JPanel implements ListCellRenderer<String> {
    public static final int CARD_WIDTH = 214;
    public static final int CARD_HEIGHT = 184;
    private static final int GAP = 6;
    private static final int ARC = 16;
    private static final int STRIP_HEIGHT = 70;

    private final IntFunction<Cocktail> cocktailAt;
    private final I18n i18n;
    private final NumberFormat percentage;
    private final JLabel glass = new JLabel();
    private final JLabel name = plainLabel();
    private final JLabel spirits = plainLabel();
    private final JLabel alcohol = plainLabel();
    private final JLabel[] chips = {plainLabel(), plainLabel(), plainLabel()};
    private Color stripColor = Theme.BACKGROUND;
    private boolean selected;

    public CocktailListCellRenderer(IntFunction<Cocktail> cocktailAt, I18n i18n) {
        super(new BorderLayout());
        this.cocktailAt = cocktailAt;
        this.i18n = i18n;
        percentage = NumberFormat.getNumberInstance(i18n.getLanguage().getLocale());
        percentage.setMaximumFractionDigits(340);
        percentage.setGroupingUsed(false);
        setOpaque(true);
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(CARD_WIDTH, CARD_HEIGHT));

        JPanel strip = new JPanel(new BorderLayout());
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(CARD_WIDTH, STRIP_HEIGHT));
        strip.setBorder(BorderFactory.createEmptyBorder(GAP + 6, GAP + 10, 4, GAP + 8));
        glass.setHorizontalAlignment(SwingConstants.CENTER);
        strip.add(glass, BorderLayout.CENTER);
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badge.setOpaque(false);
        Theme.styleChip(alcohol, Theme.alcoholColor(Tags.AlcoholRange.UNKNOWN), Color.WHITE);
        alcohol.setFont(alcohol.getFont().deriveFont(Font.BOLD, 11f));
        badge.add(alcohol);
        strip.add(badge, BorderLayout.NORTH);
        add(strip, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(8, GAP + 12, GAP + 8, GAP + 10));
        name.setFont(Theme.font(name, Font.BOLD, 15f));
        name.setForeground(Theme.TEXT);
        body.add(leftAligned(name));
        body.add(Box.createVerticalStrut(6));
        Theme.styleChip(spirits, Theme.SPIRIT_BACKGROUND, Theme.SPIRIT_TEXT);
        body.add(leftAligned(spirits));
        body.add(Box.createVerticalStrut(5));
        JPanel flavors = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        flavors.setOpaque(false);
        for (JLabel chip : chips) {
            Theme.styleChip(chip, Theme.FLAVOR_BACKGROUND, Theme.FLAVOR_TEXT);
            flavors.add(chip);
            flavors.add(Box.createHorizontalStrut(4));
        }
        flavors.setAlignmentX(LEFT_ALIGNMENT);
        body.add(flavors);
        add(body, BorderLayout.CENTER);
    }

    private static JPanel leftAligned(JLabel label) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(label, BorderLayout.WEST);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height + 2));
        return row;
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                   boolean isSelected, boolean hasFocus) {
        final Cocktail cocktail = cocktailAt.apply(index);
        selected = isSelected;
        name.setText(cocktail.getName());

        final List<Tags.BaseSpirit> spiritList = Arrays.stream(Tags.BaseSpirit.values())
                .filter(cocktail.getTags().getBaseSpirits()::contains)
                .collect(Collectors.toList());
        final String spiritNames = spiritList.stream()
                .map(spirit -> i18n.text("spirit." + spirit.name()))
                .collect(Collectors.joining(" / "));
        spirits.setText(i18n.text("result.spirits",
                spiritNames.isEmpty() ? i18n.text("result.unlabelled") : spiritNames));
        stripColor = Theme.spiritTint(spiritList.isEmpty() ? null : spiritList.get(0));
        glass.setIcon(new GlassIcon(GlassIcon.typeOf(cocktail.getGlass()), 44));

        final List<String> flavorNames = Arrays.stream(Tags.Flavor.values())
                .filter(cocktail.getTags().getFlavors()::contains)
                .map(flavor -> i18n.text("flavor." + flavor.name()))
                .collect(Collectors.toList());
        final String fullFlavors = i18n.text("result.flavors", flavorNames.isEmpty()
                ? i18n.text("result.unlabelled") : String.join(" / ", flavorNames));
        for (int chipIndex = 0; chipIndex < chips.length; chipIndex++) {
            final JLabel chip = chips[chipIndex];
            chip.setText("");
            if (flavorNames.isEmpty() && chipIndex == 0) {
                chip.setText(i18n.text("result.unlabelled"));
            } else if (chipIndex < 2 && chipIndex < flavorNames.size()) {
                chip.setText(flavorNames.get(chipIndex));
            } else if (chipIndex == 2 && flavorNames.size() > 2) {
                chip.setText("+" + (flavorNames.size() - 2));
            }
            chip.setVisible(!chip.getText().isEmpty());
        }

        alcohol.setText(cocktail.getAbv() == null ? i18n.text("alcohol.UNKNOWN")
                : i18n.text("result.abv", percentage.format(cocktail.getAbv()),
                        i18n.text("result.abv." + cocktail.getAlcoholRange().name())));
        alcohol.setBackground(Theme.alcoholColor(cocktail.getAlcoholRange()));
        final String summary = cocktail.getName() + " | " + spirits.getText() + " | "
                + fullFlavors + " | " + alcohol.getText() + " | "
                + i18n.text("result.abv.tooltip", i18n.text("alcohol." + cocktail.getAlcoholRange().name()));
        setToolTipText(summary);
        getAccessibleContext().setAccessibleName(summary);
        return this;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth() - GAP * 2;
        int height = getHeight() - GAP * 2;
        g.setColor(Theme.CARD);
        g.fillRoundRect(GAP, GAP, width, height, ARC, ARC);
        g.setClip(GAP, GAP, width, STRIP_HEIGHT - GAP);
        g.setColor(stripColor);
        g.fillRoundRect(GAP, GAP, width, STRIP_HEIGHT + ARC, ARC, ARC);
        g.setClip(null);
        g.setColor(selected ? Theme.ACCENT : Theme.CARD_BORDER);
        g.setStroke(new BasicStroke(selected ? 3f : 1f));
        g.drawRoundRect(GAP, GAP, width - 1, height - 1, ARC, ARC);
        g.dispose();
    }

    private static JLabel plainLabel() {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", Boolean.TRUE);
        return label;
    }
}
