package org.example.cocktailcraft.view_custom_recipe;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.app.AppBuilder;
import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.data_access.InMemorySessionDataAccessObject;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeController;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipePresenter;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeViewModel;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInteractor;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.customize.CustomizeView;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.view.profile.ProfileView;
import org.example.cocktailcraft.view.signup.SignupView;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

public class ViewCustomRecipeIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void applicationNavigationTest() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        final Path recipeFile =
                tempDir.resolve("custom-recipes.json");

        SwingUtilities.invokeAndWait(() -> {
            final JFrame frame = new AppBuilder()
                    .addSearchView()
                    .addSearchUseCase()
                    .addClickUseCase()
                    .addFavouriteUseCase()
                    .addSignupUseCase()
                    .addLoginUseCase()
                    .addCustomizeUseCase(
                            new FileCustomRecipeDataAccessObject(
                                    recipeFile))
                    .addProfileUseCase()
                    .addViewCustomRecipeUseCase()
                    .addMainPageView()
                    .build();

            try {
                final Container content =
                        frame.getContentPane();

                final LoginView login =
                        find(content, LoginView.class, null);

                final SignupView signup =
                        find(content, SignupView.class, null);

                final MainPageView home =
                        find(content, MainPageView.class, null);

                final ProfileView profile =
                        find(content, ProfileView.class, null);

                final ViewCustomRecipeView details =
                        find(profile, ViewCustomRecipeView.class, null);

                final List<JList<?>> lists = new ArrayList<>();
                collectLists(profile, lists);
                assertEquals(2, lists.size());
                final JList<?> recipes = lists.get(1);

                assertTrue(login.isVisible());
                assertFalse(profile.isVisible());
                assertFalse(details.isVisible());

                registerAndLogin(login, signup);

                assertTrue(home.isVisible());

                find(content, JButton.class, "Profile")
                        .doClick(0);

                assertTrue(profile.isVisible());
                assertFalse(home.isVisible());
                assertFalse(details.isVisible());

                assertEquals(0, lists.get(0).getModel().getSize());
                assertEquals(0, recipes.getModel().getSize());
                assertTrue(recipes.isSelectionEmpty());
                assertTextAreas(details, "", "");

                find(profile, JButton.class, "Back to Home").doClick(0);
                assertTrue(home.isVisible());
                assertFalse(profile.isVisible());

                find(home, JList.class, null).setSelectedIndex(0);
                find(home, JButton.class, "Customize").doClick(0);

                final CustomizeView customize = find(content, CustomizeView.class, null);
                assertTrue(customize.isVisible());
                find(customize, JTextField.class, null).setText("Recipe A");
                find(customize, JTextArea.class, null).setText("Sample instructions.");
                find(customize, JButton.class, "Save").doClick(0);
                find(customize, JButton.class, "Cancel").doClick(0);

                find(content, JButton.class, "Profile").doClick(0);
                assertEquals(1, recipes.getModel().getSize());
                recipes.setSelectedIndex(0);
                assertTrue(profile.isVisible());
                assertTrue(details.isVisible());
                assertFalse(home.isVisible());
                assertNotNull(find(details, JLabel.class, "Recipe Name: Recipe A"));

                final List<JTextArea> areas = new ArrayList<>();
                collectComponents(details, JTextArea.class, areas);
                assertEquals(2, areas.size());
                assertFalse(areas.get(0).getText().isBlank());
                assertEquals("Sample instructions.", areas.get(1).getText());

                recipes.clearSelection();
                assertFalse(details.isVisible());
                assertTextAreas(details, "", "");
                find(profile, JButton.class, "Back to Home").doClick(0);
                assertTrue(home.isVisible());
                assertFalse(profile.isVisible());

            } finally {
                frame.dispose();
            }
        });
    }

    @Test
    void actualFileRetrievalTest() throws Exception {
        final Path recipeFile =
                tempDir.resolve("custom-recipes.json");

        final FileCustomRecipeDataAccessObject storage =
                new FileCustomRecipeDataAccessObject(recipeFile);

        storage.save(createRecipe(
                "recipe-1", "user-1",
                "Recipe A", "Sample instructions."));

        assertTrue(Files.exists(recipeFile));

        final FileCustomRecipeDataAccessObject reader =
                new FileCustomRecipeDataAccessObject(recipeFile);

        SwingUtilities.invokeAndWait(() -> {
            final InMemorySessionDataAccessObject session =
                    new InMemorySessionDataAccessObject();

            session.setCurrentUserId("user-1");

            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipeController controller =
                    createController(reader, session, viewModel);

            controller.execute("recipe-1");

            assertTrue(viewModel.getState().isViewSuccessful());

            assertEquals("recipe-1",
                    viewModel.getState().getRecipeId());

            assertNotNull(find(
                    view, JLabel.class,
                    "Recipe Name: Recipe A"));

            assertTextAreas(
                    view,
                    "Orange Juice - 100 ml\n",
                    "Sample instructions."
            );
        });
    }

    @Test
    void duplicateRecipeNamesTest() throws Exception {
        final FileCustomRecipeDataAccessObject storage =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json"));

        storage.save(createRecipe(
                "recipe-1", "user-1",
                "Recipe A", "First instructions."));

        storage.save(createRecipe(
                "recipe-2", "user-1",
                "Recipe A", "Second instructions."));

        SwingUtilities.invokeAndWait(() -> {
            final InMemorySessionDataAccessObject session =
                    new InMemorySessionDataAccessObject();

            session.setCurrentUserId("user-1");

            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipeController controller =
                    createController(storage, session, viewModel);

            controller.execute("recipe-1");

            assertEquals("recipe-1",
                    viewModel.getState().getRecipeId());

            assertTextAreas(
                    view,
                    "Orange Juice - 100 ml\n",
                    "First instructions."
            );

            controller.execute("recipe-2");

            assertEquals("recipe-2",
                    viewModel.getState().getRecipeId());

            assertTextAreas(
                    view,
                    "Orange Juice - 100 ml\n",
                    "Second instructions."
            );
        });
    }

    @Test
    void ownershipValidationTest() throws Exception {
        final FileCustomRecipeDataAccessObject storage =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json"));

        storage.save(createRecipe(
                "recipe-1", "user-1",
                "Recipe A", "Private instructions A."));

        storage.save(createRecipe(
                "recipe-2", "user-2",
                "Recipe B", "Private instructions B."));

        SwingUtilities.invokeAndWait(() -> {
            final InMemorySessionDataAccessObject session =
                    new InMemorySessionDataAccessObject();

            session.setCurrentUserId("user-1");

            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipeController controller =
                    createController(storage, session, viewModel);

            controller.execute("recipe-1");

            assertTrue(viewModel.getState().isViewSuccessful());

            assertTextAreas(
                    view,
                    "Orange Juice - 100 ml\n",
                    "Private instructions A."
            );

            controller.execute("recipe-2");

            assertFailure(
                    viewModel,
                    view,
                    "Recipe not found or access denied."
            );

            session.setCurrentUserId("user-2");

            controller.execute("recipe-1");

            assertFailure(
                    viewModel,
                    view,
                    "Recipe not found or access denied."
            );

            controller.execute("recipe-2");

            assertTrue(viewModel.getState().isViewSuccessful());

            assertTextAreas(
                    view,
                    "Orange Juice - 100 ml\n",
                    "Private instructions B."
            );
        });
    }

    @Test
    void clearDetailsAfterBackActionTest() throws Exception {
        final FileCustomRecipeDataAccessObject storage =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json"));

        storage.save(createRecipe(
                "recipe-1", "user-1",
                "Recipe A", "Sample instructions."));

        SwingUtilities.invokeAndWait(() -> {
            final InMemorySessionDataAccessObject session =
                    new InMemorySessionDataAccessObject();

            session.setCurrentUserId("user-1");

            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipeController controller =
                    createController(storage, session, viewModel);

            view.setBackAction(viewModel::clearState);

            controller.execute("recipe-1");

            assertTrue(viewModel.getState().isViewSuccessful());

            find(view, JButton.class, "Back to Profile")
                    .doClick(0);

            assertFalse(viewModel.getState().isViewSuccessful());

            assertEquals("",
                    viewModel.getState().getRecipeId());

            assertEquals("",
                    viewModel.getState().getRecipeName());

            assertEquals("",
                    viewModel.getState().getErrorMessage());

            assertTextAreas(view, "", "");
        });
    }

    @Test
    void missingRecipeTest() throws Exception {
        final FileCustomRecipeDataAccessObject storage =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json"));

        storage.save(createRecipe(
                "recipe-1", "user-1",
                "Recipe A", "Sample instructions."));

        SwingUtilities.invokeAndWait(() -> {
            final InMemorySessionDataAccessObject session =
                    new InMemorySessionDataAccessObject();

            session.setCurrentUserId("user-1");

            final ViewCustomRecipeViewModel viewModel =
                    new ViewCustomRecipeViewModel();

            final ViewCustomRecipeView view =
                    new ViewCustomRecipeView(viewModel);

            final ViewCustomRecipeController controller =
                    createController(storage, session, viewModel);

            controller.execute("recipe-1");

            assertTrue(viewModel.getState().isViewSuccessful());

            controller.execute("missing-recipe");

            assertFailure(
                    viewModel,
                    view,
                    "Recipe not found or access denied."
            );
        });
    }

    private ViewCustomRecipeController createController(
            FileCustomRecipeDataAccessObject storage,
            InMemorySessionDataAccessObject session,
            ViewCustomRecipeViewModel viewModel) {

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(viewModel);

        final ViewCustomRecipeInteractor interactor =
                new ViewCustomRecipeInteractor(
                        storage, session, presenter);

        return new ViewCustomRecipeController(interactor);
    }

    private CustomRecipe createRecipe(
            String recipeId,
            String ownerId,
            String recipeName,
            String instructions) {

        return new CustomRecipe(
                recipeId,
                ownerId,
                "original-1",
                recipeName,
                List.of(
                        new RecipeIngredient(
                                "Orange Juice", "100", "ml")
                ),
                instructions
        );
    }

    private void registerAndLogin(
            LoginView login, SignupView signup) {

        find(login, JButton.class, "Create an account")
                .doClick(0);

        find(signup, JTextField.class, null)
                .setText("Alice");

        final List<JPasswordField> passwordFields =
                new ArrayList<>();

        collectComponents(
                signup, JPasswordField.class, passwordFields);

        assertEquals(2, passwordFields.size());

        passwordFields.get(0).setText("test-password");
        passwordFields.get(1).setText("test-password");

        find(signup, JButton.class, "Sign Up")
                .doClick(0);

        assertTrue(login.isVisible());

        find(login, JTextField.class, null)
                .setText("Alice");

        find(login, JPasswordField.class, null)
                .setText("test-password");

        find(login, JButton.class, "Log In")
                .doClick(0);
    }

    private void assertFailure(
            ViewCustomRecipeViewModel viewModel,
            ViewCustomRecipeView view,
            String expectedError) {

        assertFalse(viewModel.getState().isViewSuccessful());

        assertEquals("",
                viewModel.getState().getRecipeId());

        assertEquals("",
                viewModel.getState().getRecipeName());

        assertTrue(
                viewModel.getState().getIngredients().isEmpty());

        assertEquals("",
                viewModel.getState().getInstructions());

        assertEquals(expectedError,
                viewModel.getState().getErrorMessage());

        assertNotNull(find(
                view, JLabel.class, expectedError));

        assertTextAreas(view, "", "");
    }

    private void assertTextAreas(
            ViewCustomRecipeView view,
            String expectedIngredients,
            String expectedInstructions) {

        final List<JTextArea> textAreas =
                new ArrayList<>();

        collectComponents(
                view, JTextArea.class, textAreas);

        assertEquals(2, textAreas.size());

        assertEquals(expectedIngredients,
                textAreas.get(0).getText());

        assertEquals(expectedInstructions,
                textAreas.get(1).getText());
    }

    private static <T extends Component> T find(
            Container parent, Class<T> type, String text) {

        final T result = findOrNull(parent, type, text);

        assertNotNull(result,
                "Missing " + type.getSimpleName() + " " + text);

        return result;
    }

    private static <T extends Component> T findOrNull(
            Container parent, Class<T> type, String text) {

        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)
                    && (text == null
                    || child instanceof JButton
                    && text.equals(((JButton) child).getText())
                    || child instanceof JLabel
                    && text.equals(((JLabel) child).getText()))) {

                return type.cast(child);
            }

            if (child instanceof Container) {
                final T result = findOrNull(
                        (Container) child, type, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private static void collectLists(Container parent, List<JList<?>> lists) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JList<?>) {
                lists.add((JList<?>) child);
            }
            if (child instanceof Container) {
                collectLists((Container) child, lists);
            }
        }
    }

    private static <T extends Component> void collectComponents(
            Container parent, Class<T> type, List<T> results) {

        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                results.add(type.cast(child));
            }

            if (child instanceof Container) {
                collectComponents(
                        (Container) child, type, results);
            }
        }
    }
}
