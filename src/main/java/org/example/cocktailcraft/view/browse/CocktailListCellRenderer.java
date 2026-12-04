package org.example.cocktailcraft.view.browse;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.view.language.I18n;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.UIManager;
import javax.swing.border.Border;

/** Shows metadata for the entity at the displayed row while preserving the list's name model. */
public final class CocktailListCellRenderer extends JPanel implements ListCellRenderer<String> {
    private final IntFunction<Cocktail> cocktailAt;
    private final I18n i18n;
    private final NumberFormat percentage;
    private final JLabel name = plainLabel();
    private final JLabel spirits = plainLabel();
    private final JLabel flavorHeading = plainLabel();
    private final JLabel alcohol = plainLabel();
    private final JLabel[] chips = {plainLabel(), plainLabel(), plainLabel()};

    public CocktailListCellRenderer(IntFunction<Cocktail> cocktailAt, I18n i18n) {
        super(new BorderLayout(0, 4));
        this.cocktailAt = cocktailAt;
        this.i18n = i18n;
        percentage = NumberFormat.getNumberInstance(i18n.getLanguage().getLocale());
        percentage.setMaximumFractionDigits(340);
        percentage.setGroupingUsed(false);

        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        heading.add(name, BorderLayout.NORTH);
        heading.add(spirits, BorderLayout.SOUTH);
        add(heading, BorderLayout.NORTH);

        JPanel flavors = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        flavors.setOpaque(false);
        flavorHeading.setText(i18n.text("flavors"));
        flavors.add(flavorHeading);
        for (JLabel chip : chips) {
            chip.setOpaque(true);
            chip.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
            flavors.add(chip);
        }
        JPanel metadata = new JPanel(new BorderLayout(12, 0));
        metadata.setOpaque(false);
        metadata.add(flavors, BorderLayout.CENTER);
        metadata.add(alcohol, BorderLayout.EAST);
        add(metadata, BorderLayout.SOUTH);
        setOpaque(true);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                   boolean selected, boolean hasFocus) {
        final Cocktail cocktail = cocktailAt.apply(index);
        final Color background = selected ? list.getSelectionBackground() : list.getBackground();
        final Color foreground = selected ? list.getSelectionForeground() : list.getForeground();
        final Color secondary = selected ? foreground : blend(foreground, background, 0.8);
        setBackground(background);
        name.setText(cocktail.getName());
        name.setFont(list.getFont().deriveFont(Font.BOLD));
        name.setForeground(foreground);

        final String spiritNames = Arrays.stream(Tags.BaseSpirit.values())
                .filter(cocktail.getTags().getBaseSpirits()::contains)
                .map(spirit -> i18n.text("spirit." + spirit.name()))
                .collect(Collectors.joining(" / "));
        spirits.setText(i18n.text("result.spirits",
                spiritNames.isEmpty() ? i18n.text("result.unlabelled") : spiritNames));
        spirits.setFont(list.getFont().deriveFont(Font.PLAIN));
        spirits.setForeground(secondary);

        final List<String> flavorNames = Arrays.stream(Tags.Flavor.values())
                .filter(cocktail.getTags().getFlavors()::contains)
                .map(flavor -> i18n.text("flavor." + flavor.name()))
                .collect(Collectors.toList());
        final String fullFlavors = i18n.text("result.flavors", flavorNames.isEmpty()
                ? i18n.text("result.unlabelled") : String.join(" / ", flavorNames));
        flavorHeading.setFont(list.getFont().deriveFont(Font.PLAIN));
        flavorHeading.setForeground(secondary);
        for (int chipIndex = 0; chipIndex < chips.length; chipIndex++) {
            final JLabel chip = chips[chipIndex];
            chip.setVisible(false);
            chip.setText("");
            if (flavorNames.isEmpty() && chipIndex == 0) {
                chip.setText(i18n.text("result.unlabelled"));
            } else if (chipIndex < 2 && chipIndex < flavorNames.size()) {
                chip.setText(flavorNames.get(chipIndex));
            } else if (chipIndex == 2 && flavorNames.size() > 2) {
                chip.setText("+" + (flavorNames.size() - 2));
            }
            chip.setVisible(!chip.getText().isEmpty());
            chip.setFont(list.getFont().deriveFont(Font.PLAIN));
            chip.setForeground(foreground);
            chip.setBackground(blend(foreground, background, 0.08));
        }

        alcohol.setText(cocktail.getAbv() == null ? i18n.text("alcohol.UNKNOWN")
                : i18n.text("result.abv", percentage.format(cocktail.getAbv()),
                        i18n.text("result.abv." + cocktail.getAlcoholRange().name())));
        alcohol.setFont(list.getFont().deriveFont(Font.BOLD));
        alcohol.setForeground(foreground);
        final String summary = cocktail.getName() + " | " + spirits.getText() + " | "
                + fullFlavors + " | " + alcohol.getText() + " | "
                + i18n.text("result.abv.tooltip", i18n.text("alcohol." + cocktail.getAlcoholRange().name()));
        setToolTipText(summary);
        getAccessibleContext().setAccessibleName(summary);

        Border focus = hasFocus ? UIManager.getBorder("List.focusCellHighlightBorder") : null;
        if (focus == null) {
            focus = BorderFactory.createEmptyBorder(1, 1, 1, 1);
        }
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, blend(foreground, background, 0.12)),
                BorderFactory.createCompoundBorder(focus, BorderFactory.createEmptyBorder(8, 8, 8, 8))));
        return this;
    }

    private static JLabel plainLabel() {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", Boolean.TRUE);
        return label;
    }

    private static Color blend(Color foreground, Color background, double amount) {
        return new Color((int) (foreground.getRed() * amount + background.getRed() * (1 - amount)),
                (int) (foreground.getGreen() * amount + background.getGreen() * (1 - amount)),
                (int) (foreground.getBlue() * amount + background.getBlue() * (1 - amount)));
    }
}
