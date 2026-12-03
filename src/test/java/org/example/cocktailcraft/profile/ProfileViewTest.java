package org.example.cocktailcraft.profile;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.interface_adapter.profile.ProfilePresenter;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModel;
import org.example.cocktailcraft.use_case.profile.ProfileOutputData;
import org.example.cocktailcraft.view.profile.ProfileView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProfileViewTest {

    @Test
    void initialViewTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            assertTrue(hasLabel(view, "Username: "));

            assertLists(view, List.of(), List.of());
        });
    }

    @Test
    void successfulProfileDisplayTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            assertTrue(hasLabel(view, "Username: alice"));

            assertLists(
                    view,
                    List.of("Item A", "Item B"),
                    List.of("Recipe A")
            );
        });
    }

    @Test
    void failedProfileDisplayTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            presenter.prepareFailView(
                    "Unable to load profile information.");

            assertTrue(hasLabel(
                    view,
                    "Unable to load profile information."
            ));

            assertFalse(hasLabel(view, "Username: alice"));

            assertLists(view, List.of(), List.of());
        });
    }

    @Test
    void switchProfileTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            assertTrue(hasLabel(view, "Username: alice"));

            presenter.prepareSuccessView(
                    new ProfileOutputData(
                            "bob",
                            List.of("Item C"),
                            List.of(
                                    new ProfileRecipeSummary(
                                            "recipe-2", "Recipe B")
                            )
                    )
            );

            assertTrue(hasLabel(view, "Username: bob"));
            assertFalse(hasLabel(view, "Username: alice"));

            assertLists(
                    view,
                    List.of("Item C"),
                    List.of("Recipe B")
            );
        });
    }

    @Test
    void clearProfileViewTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            viewModel.clearState();

            assertTrue(hasLabel(view, "Username: "));
            assertFalse(hasLabel(view, "Username: alice"));

            assertLists(view, List.of(), List.of());
        });
    }

    @Test
    void backButtonTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileView view =
                    new ProfileView(new ProfileViewModel());

            final AtomicInteger actionCount =
                    new AtomicInteger();

            view.setBackAction(
                    () -> actionCount.incrementAndGet());

            findButton(view, "Back to Home").doClick();

            assertEquals(1, actionCount.get());
        });
    }

    @Test
    void logoutButtonTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileView view =
                    new ProfileView(new ProfileViewModel());

            final AtomicInteger actionCount =
                    new AtomicInteger();

            view.setLogoutAction(
                    () -> actionCount.incrementAndGet());

            findButton(view, "Log Out").doClick();

            assertEquals(1, actionCount.get());
        });
    }

    @Test
    void translatedProfileTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final I18n i18n = new I18n(Language.FRENCH);

            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel, i18n);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            assertTrue(hasLabel(view, "Mon profil"));

            presenter.prepareFailView(
                    "Unable to load profile information.");

            assertTrue(hasLabel(
                    view,
                    "Impossible de charger les informations du profil."
            ));

            assertEquals(
                    "Retour à l'accueil",
                    findButton(
                            view,
                            "Retour à l'accueil"
                    ).getText()
            );
        });
    }

    @Test
    void viewDetailsButtonInitiallyDisabledTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final JButton detailsButton =
                    findButton(view, "View Details");

            assertFalse(detailsButton.isEnabled());

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            assertFalse(detailsButton.isEnabled());
        });
    }

    @Test
    void viewDetailsSelectionTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            final AtomicReference<String> selectedRecipeId =
                    new AtomicReference<>();

            view.setViewDetailsAction(selectedRecipeId::set);

            presenter.prepareSuccessView(createOutputData());

            final List<JList<?>> lists = new ArrayList<>();
            collectLists(view, lists);

            assertEquals(2, lists.size());

            final JList<?> recipeList = lists.get(1);

            final JButton detailsButton =
                    findButton(view, "View Details");

            assertFalse(detailsButton.isEnabled());

            recipeList.setSelectedIndex(0);

            assertTrue(detailsButton.isEnabled());

            detailsButton.doClick();

            assertEquals("recipe-1", selectedRecipeId.get());

            recipeList.clearSelection();

            assertFalse(detailsButton.isEnabled());
        });
    }

    @Test
    void duplicateRecipeSelectionTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            final AtomicReference<String> selectedRecipeId =
                    new AtomicReference<>();

            view.setViewDetailsAction(selectedRecipeId::set);

            presenter.prepareSuccessView(
                    new ProfileOutputData(
                            "alice",
                            List.of(),
                            List.of(
                                    new ProfileRecipeSummary(
                                            "recipe-1", "Recipe A"),
                                    new ProfileRecipeSummary(
                                            "recipe-2", "Recipe A")
                            )
                    )
            );

            final List<JList<?>> lists = new ArrayList<>();
            collectLists(view, lists);

            assertEquals(2, lists.size());

            final JList<?> recipeList = lists.get(1);

            final JButton detailsButton =
                    findButton(view, "View Details");

            recipeList.setSelectedIndex(0);
            detailsButton.doClick();

            assertEquals("recipe-1", selectedRecipeId.get());

            recipeList.setSelectedIndex(1);
            detailsButton.doClick();

            assertEquals("recipe-2", selectedRecipeId.get());
        });
    }

    @Test
    void clearSelectionAfterFailureTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final ProfileViewModel viewModel =
                    new ProfileViewModel();

            final ProfileView view =
                    new ProfileView(viewModel);

            final ProfilePresenter presenter =
                    new ProfilePresenter(viewModel);

            presenter.prepareSuccessView(createOutputData());

            final List<JList<?>> lists = new ArrayList<>();
            collectLists(view, lists);

            assertEquals(2, lists.size());

            final JList<?> recipeList = lists.get(1);

            final JButton detailsButton =
                    findButton(view, "View Details");

            recipeList.setSelectedIndex(0);

            assertTrue(detailsButton.isEnabled());

            presenter.prepareFailView(
                    "Unable to load profile information.");

            assertFalse(detailsButton.isEnabled());
            assertTrue(recipeList.isSelectionEmpty());
            assertEquals(0, recipeList.getModel().getSize());
        });
    }

    private ProfileOutputData createOutputData() {
        return new ProfileOutputData(
                "alice",
                List.of("Item A", "Item B"),
                List.of(
                        new ProfileRecipeSummary(
                                "recipe-1", "Recipe A")
                )
        );
    }

    private void assertLists(ProfileView view,
                             List<String> expectedFavourites,
                             List<String> expectedRecipes) {

        final List<JList<?>> lists = new ArrayList<>();

        collectLists(view, lists);

        assertEquals(2, lists.size());

        assertEquals(
                expectedFavourites,
                getListContents(lists.get(0))
        );

        assertEquals(
                expectedRecipes,
                getListContents(lists.get(1))
        );
    }

    private List<String> getListContents(JList<?> list) {
        final List<String> contents = new ArrayList<>();

        for (int i = 0; i < list.getModel().getSize(); i++) {
            final Object element =
                    list.getModel().getElementAt(i);

            if (element instanceof ProfileRecipeSummary) {
                final ProfileRecipeSummary summary =
                        (ProfileRecipeSummary) element;

                contents.add(summary.getRecipeName());
            } else {
                contents.add(element.toString());
            }
        }

        return contents;
    }

    private void collectLists(Container container,
                              List<JList<?>> lists) {

        for (Component component : container.getComponents()) {
            if (component instanceof JList<?>) {
                lists.add((JList<?>) component);
            }

            if (component instanceof Container) {
                collectLists((Container) component, lists);
            }
        }
    }

    private boolean hasLabel(Container container, String text) {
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

    private JButton findButton(Container container, String text) {
        final JButton button = findButtonOrNull(container, text);

        if (button == null) {
            throw new AssertionError("Button not found: " + text);
        }

        return button;
    }

    private JButton findButtonOrNull(Container container,
                                     String text) {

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
