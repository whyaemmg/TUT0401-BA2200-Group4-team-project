package org.example.cocktailcraft.view_custom_recipe;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipePresenter;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeViewModel;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeOutputData;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ViewCustomRecipeViewTest {

    @Test
    void initialViewTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            assertTrue(hasLabel(view, "Recipe Details"));

            assertTrue(hasLabel(view, ""));

            assertTextAreas(view, "", "");

            assertTrue(findButton(
                    view, "Back to Profile").isEnabled());
        });
    }

    @Test
    void successfulDetailsDisplayTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipePresenter presenter =
                    new ViewCustomRecipePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            assertTrue(hasLabel(
                    view, "Recipe Name: Recipe A"));

            assertTextAreas(
                    view,
                    "Orange Juice - 100 ml\n",
                    "Sample instructions."
            );

            assertTrue(hasLabel(view, " "));
        });
    }

    @Test
    void readOnlyDetailsTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipePresenter presenter =
                    new ViewCustomRecipePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            final List<JTextArea> textAreas =
                    new ArrayList<>();

            collectTextAreas(view, textAreas);

            assertEquals(2, textAreas.size());

            assertFalse(textAreas.get(0).isEditable());
            assertFalse(textAreas.get(1).isEditable());
        });
    }

    @Test
    void failedDetailsDisplayTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipePresenter presenter =
                    new ViewCustomRecipePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            presenter.prepareFailView(
                    "Recipe not found or access denied.");

            assertTrue(hasLabel(
                    view,
                    "Recipe not found or access denied."
            ));

            assertFalse(hasLabel(
                    view, "Recipe Name: Recipe A"));

            assertTextAreas(view, "", "");
        });
    }

    @Test
    void switchRecipeTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipePresenter presenter =
                    new ViewCustomRecipePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            assertTrue(hasLabel(
                    view, "Recipe Name: Recipe A"));

            presenter.prepareSuccessView(
                    new ViewCustomRecipeOutputData(
                            "recipe-2",
                            "Recipe B",
                            List.of(
                                    new RecipeIngredient(
                                            "Apple Juice",
                                            "200",
                                            "ml")
                            ),
                            "Different sample instructions."
                    )
            );

            assertTrue(hasLabel(
                    view, "Recipe Name: Recipe B"));

            assertFalse(hasLabel(
                    view, "Recipe Name: Recipe A"));

            assertTextAreas(
                    view,
                    "Apple Juice - 200 ml\n",
                    "Different sample instructions."
            );
        });
    }

    @Test
    void clearDetailsViewTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipePresenter presenter =
                    new ViewCustomRecipePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            viewModel.clearState();

            assertFalse(hasLabel(
                    view, "Recipe Name: Recipe A"));

            assertTrue(hasLabel(view, ""));
            assertTrue(hasLabel(view, " "));

            assertTextAreas(view, "", "");
        });
    }

    @Test
    void backButtonTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final AtomicInteger actionCount =
                    new AtomicInteger();

            view.setBackAction(
                    () -> actionCount.incrementAndGet());

            findButton(
                    view, "Back to Profile").doClick();

            assertEquals(1, actionCount.get());
        });
    }

    @Test
    void translatedDetailsViewTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final I18n i18n =
                    new I18n(Language.FRENCH);

            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel, i18n);

            final ViewCustomRecipePresenter presenter =
                    new ViewCustomRecipePresenter(viewModel);

            assertTrue(hasLabel(
                    view, "Détails de la recette"));

            presenter.prepareSuccessView(createOutputData());

            assertTrue(hasLabel(
                    view, "Nom de la recette: Recipe A"));

            assertEquals(
                    "Retour au profil",
                    findButton(
                            view, "Retour au profil").getText()
            );

            presenter.prepareFailView(
                    "Unable to load recipe details.");

            assertTrue(hasLabel(
                    view,
                    "Impossible de charger les détails de la recette."
            ));

            assertFalse(hasLabel(
                    view, "Nom de la recette: Recipe A"));

            assertTextAreas(view, "", "");
        });
    }

    private ViewCustomRecipeOutputData createOutputData() {
        return new ViewCustomRecipeOutputData(
                "recipe-1",
                "Recipe A",
                List.of(
                        new RecipeIngredient(
                                "Orange Juice", "100", "ml")
                ),
                "Sample instructions."
        );
    }

    private void assertTextAreas(
            ViewCustomRecipeView view,
            String expectedIngredients,
            String expectedInstructions) {

        final List<JTextArea> textAreas =
                new ArrayList<>();

        collectTextAreas(view, textAreas);

        assertEquals(2, textAreas.size());

        assertEquals(
                expectedIngredients,
                textAreas.get(0).getText()
        );

        assertEquals(
                expectedInstructions,
                textAreas.get(1).getText()
        );
    }

    private void collectTextAreas(
            Container container,
            List<JTextArea> textAreas) {

        for (Component component : container.getComponents()) {
            if (component instanceof JTextArea) {
                textAreas.add((JTextArea) component);
            }

            if (component instanceof Container) {
                collectTextAreas(
                        (Container) component, textAreas);
            }
        }
    }

    private boolean hasLabel(
            Container container, String text) {

        for (Component component : container.getComponents()) {
            if (component instanceof JLabel) {
                final JLabel label = (JLabel) component;

                if (text.equals(label.getText())) {
                    return true;
                }
            }

            if (component instanceof Container) {
                if (hasLabel((Container) component, text)) {
                    return true;
                }
            }
        }

        return false;
    }

    private JButton findButton(
            Container container, String text) {

        final JButton button =
                findButtonOrNull(container, text);

        if (button == null) {
            throw new AssertionError(
                    "Button not found: " + text);
        }

        return button;
    }

    private JButton findButtonOrNull(
            Container container, String text) {

        for (Component component : container.getComponents()) {
            if (component instanceof JButton) {
                final JButton button = (JButton) component;

                if (text.equals(button.getText())) {
                    return button;
                }
            }

            if (component instanceof Container) {
                final JButton result = findButtonOrNull(
                        (Container) component, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }
}
