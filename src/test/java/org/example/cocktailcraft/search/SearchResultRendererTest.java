package org.example.cocktailcraft.search;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.view.browse.CocktailListCellRenderer;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.junit.jupiter.api.Test;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchResultRendererTest {
    @Test
    void showsRecipeMetadataInEachLanguageWithLocalizedDecimals() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Cocktail recipe = recipe("Gin & Tonic", Set.of(Tags.Flavor.BITTER, Tags.Flavor.SOUR_CITRUS), 13.25);
            for (Language language : Language.values()) {
                I18n i18n = new I18n(language);
                CocktailListCellRenderer renderer = new CocktailListCellRenderer(index -> recipe, i18n);
                JComponent row = render(renderer, recipe, 0, false);
                List<String> labels = labels(row);
                assertTrue(labels.contains("Gin & Tonic"));
                assertTrue(labels.contains(i18n.text("result.spirits", i18n.text("spirit.GIN"))));
                assertTrue(labels.contains(i18n.text("flavor.BITTER")));
                assertTrue(labels.contains(i18n.text("flavor.SOUR_CITRUS")));
                String decimal = language == Language.FRENCH ? "13,25" : "13.25";
                assertTrue(labels.contains(i18n.text("result.abv", decimal, i18n.text("result.abv.MEDIUM"))));
                assertTrue(row.getToolTipText().contains(i18n.text("alcohol.MEDIUM")));
            }
        });
    }

    @Test
    void limitsFlavorTagsAndIncludesEveryFlavorInTheRowTooltip() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Cocktail recipe = recipe("Many flavors", Set.of(Tags.Flavor.SWEET, Tags.Flavor.SOUR_CITRUS,
                    Tags.Flavor.BITTER, Tags.Flavor.DRY), 21.0);
            I18n i18n = new I18n(Language.ENGLISH);
            CocktailListCellRenderer renderer = new CocktailListCellRenderer(index -> recipe, i18n);
            JComponent row = render(renderer, recipe, 0, false);
            List<String> labels = labels(row);
            assertTrue(labels.contains("Sweet"));
            assertTrue(labels.contains("Sour / Citrus"));
            assertTrue(labels.contains("+2"));
            assertFalse(labels.contains("Bitter"));
            assertFalse(labels.contains("Dry"));
            assertTrue(labels.contains("21% ABV (High)"));
            for (Tags.Flavor flavor : recipe.getTags().getFlavors()) {
                assertTrue(row.getToolTipText().contains(i18n.text("flavor." + flavor.name())));
            }
            assertEquals(row.getToolTipText(), row.getAccessibleContext().getAccessibleName());
        });
    }

    @Test
    void displayedPercentagesDoNotRoundAcrossFilterRangeBoundaries() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Cocktail low = recipe("Low", Set.of(), 9.999);
            Cocktail medium = recipe("Medium", Set.of(), 19.999);
            List<Cocktail> recipes = List.of(low, medium);
            CocktailListCellRenderer renderer = new CocktailListCellRenderer(recipes::get, new I18n(Language.ENGLISH));
            assertTrue(labels(render(renderer, low, 0, false)).contains("9.999% ABV (Low)"));
            assertTrue(labels(render(renderer, medium, 1, false)).contains("19.999% ABV (Medium)"));
        });
    }

    @Test
    void reusedRendererDistinguishesMissingMetadataFromZeroAndClearsOldTags() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Cocktail rich = recipe("Rich", Set.of(Tags.Flavor.SWEET, Tags.Flavor.BITTER, Tags.Flavor.DRY), 25.0);
            Cocktail missing = new Cocktail("missing", "Unknown", List.of(), new Tags(Set.of()));
            Cocktail zero = recipe("Zero", Set.of(Tags.Flavor.SWEET), 0.0);
            List<Cocktail> recipes = List.of(rich, missing, zero);
            CocktailListCellRenderer renderer = new CocktailListCellRenderer(recipes::get, new I18n(Language.ENGLISH));
            assertTrue(labels(render(renderer, rich, 0, true)).contains("+1"));
            JComponent unknownRow = render(renderer, missing, 1, false);
            List<String> unknownLabels = labels(unknownRow);
            assertTrue(unknownLabels.contains("Base spirits: Not labelled"));
            assertTrue(unknownLabels.contains("Not labelled"));
            assertTrue(unknownLabels.contains("ABV not specified"));
            assertFalse(unknownLabels.contains("+1"));
            assertFalse(unknownRow.getToolTipText().contains("Sweet"));
            assertFalse(unknownRow.getToolTipText().contains("0% ABV"));
            assertTrue(labels(render(renderer, zero, 2, false)).contains("0% ABV (Low)"));
        });
    }

    private static JComponent render(CocktailListCellRenderer renderer, Cocktail recipe, int index, boolean selected) {
        JList<String> list = new JList<>();
        return (JComponent) renderer.getListCellRendererComponent(list, recipe.getName(), index, selected, selected);
    }

    private static Cocktail recipe(String name, Set<Tags.Flavor> flavors, Double abv) {
        return new Cocktail(name, name, List.of(), new Tags(Set.of(Tags.BaseSpirit.GIN), flavors), "", abv);
    }

    private static List<String> labels(Container parent) {
        List<String> result = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (!child.isVisible()) {
                continue;
            }
            if (child instanceof JLabel) {
                result.add(((JLabel) child).getText());
            }
            if (child instanceof Container) {
                result.addAll(labels((Container) child));
            }
        }
        return result;
    }
}
