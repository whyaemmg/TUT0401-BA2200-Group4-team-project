package org.example.cocktailcraft.app;

import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.customize.CustomizeView;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.view.profile.ProfileView;
import org.example.cocktailcraft.view.signup.SignupView;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** Covers editing a saved custom recipe from the profile page. */
class EditCustomRecipeIntegrationTest {
    private static final String EDIT = "Edit recipe";

    @TempDir
    Path tempDir;

    @Test
    void editIsOfferedOnlyAfterDetailsLoadAndUpdatesTheSameRecipe() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "alice");
            saveCustomRecipe(application, "Alice Draft");

            final ProfileView profile = openProfile(application);
            final JButton edit = find(profile, JButton.class, EDIT);
            assertFalse(edit.isEnabled());

            recipes(profile).setSelectedIndex(0);
            assertTrue(edit.isEnabled());

            edit.doClick(0);
            final CustomizeView editor = find(application, CustomizeView.class, null);
            assertTrue(editor.isVisible());
            final JTextField name = find(editor, JTextField.class, null);
            assertEquals("Alice Draft", name.getText());

            name.setText("Alice Final");
            find(editor, JButton.class, "Save").doClick(0);
            find(editor, JButton.class, "Cancel").doClick(0);

            assertTrue(profile.isVisible());
            assertFalse(editor.isVisible());
            assertEquals(1, recipes(profile).getModel().getSize());
            final ProfileRecipeSummary summary = (ProfileRecipeSummary) recipes(profile).getModel().getElementAt(0);
            assertEquals("Alice Final", summary.getRecipeName());
            assertEquals("Alice Final", stored(summary.getRecipeId()).getName());
        });
    }

    @Test
    void editChecksOwnershipAgainBeforeOpeningTheEditor() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "alice");
            saveCustomRecipe(application, "Alice Private");

            final ProfileView profile = openProfile(application);
            recipes(profile).setSelectedIndex(0);
            final JButton edit = find(profile, JButton.class, EDIT);
            assertTrue(edit.isEnabled());

            final ProfileRecipeSummary summary = (ProfileRecipeSummary) recipes(profile).getModel().getElementAt(0);
            giveToAnotherOwner(summary.getRecipeId());
            edit.doClick(0);

            assertTrue(profile.isVisible());
            assertFalse(find(application, CustomizeView.class, null).isVisible());
            assertFalse(edit.isEnabled());
            assertNotNull(find(find(profile, ViewCustomRecipeView.class, null), JLabel.class,
                    "Recipe not found or access denied."));
        });
    }

    @Test
    void switchingTabsClearsDetailsAndLogoutReturnsToFirstTab() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "alice");
            saveCustomRecipe(application, "Alice Tabs");

            final ProfileView profile = openProfile(application);
            final JTabbedPane tabs = find(profile, JTabbedPane.class, null);
            final ViewCustomRecipeView details = find(profile, ViewCustomRecipeView.class, null);

            recipes(profile).setSelectedIndex(0);
            assertEquals(1, tabs.getSelectedIndex());
            assertTrue(details.isVisible());

            tabs.setSelectedIndex(0);
            assertTrue(recipes(profile).isSelectionEmpty());
            assertFalse(details.isVisible());
            assertFalse(find(profile, JButton.class, EDIT).isEnabled());

            tabs.setSelectedIndex(1);
            find(profile, JButton.class, "Log Out").doClick(0);
            assertEquals(0, tabs.getSelectedIndex());

            login(application, "alice");
            openProfile(application);
            assertEquals(0, tabs.getSelectedIndex());
        });
    }

    private void saveCustomRecipe(JFrame application, String recipeName) {
        final MainPageView home = find(application, MainPageView.class, null);
        final CustomizeView editor = find(application, CustomizeView.class, null);
        find(home, JList.class, null).setSelectedIndex(0);
        find(home, JButton.class, "Customize").doClick(0);
        assertTrue(editor.isVisible());
        find(editor, JTextField.class, null).setText(recipeName);
        find(editor, JButton.class, "Save").doClick(0);
        find(editor, JButton.class, "Cancel").doClick(0);
        assertTrue(home.isVisible());
    }

    private FileCustomRecipeDataAccessObject storage() {
        return new FileCustomRecipeDataAccessObject(tempDir.resolve("custom-recipes.json"));
    }

    private CustomRecipe stored(String recipeId) {
        try {
            return storage().findById(recipeId).orElseThrow();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void giveToAnotherOwner(String recipeId) {
        try {
            final CustomRecipe recipe = stored(recipeId);
            storage().save(new CustomRecipe(recipe.getId(), "other-owner", recipe.getOriginalCocktailId(),
                    recipe.getName(), recipe.getIngredients(), recipe.getInstructions()));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static JList<?> recipes(ProfileView profile) {
        final List<JList> lists = new ArrayList<>();
        collect(profile, JList.class, lists);
        assertEquals(2, lists.size());
        return lists.get(1);
    }

    private ProfileView openProfile(JFrame application) {
        find(application.getContentPane(), JButton.class, "Profile").doClick(0);
        final ProfileView profile = find(application, ProfileView.class, null);
        assertTrue(profile.isVisible());
        return profile;
    }

    private void registerAndLogin(JFrame application, String username) {
        final LoginView login = find(application, LoginView.class, null);
        final SignupView signup = find(application, SignupView.class, null);
        find(login, JButton.class, "Create an account").doClick(0);
        assertTrue(signup.isVisible());
        find(signup, JTextField.class, null).setText(username);
        final List<JPasswordField> passwords = new ArrayList<>();
        collect(signup, JPasswordField.class, passwords);
        passwords.forEach(field -> field.setText("test-password"));
        find(signup, JButton.class, "Sign Up").doClick(0);
        login(application, username);
    }

    private void login(JFrame application, String username) {
        final LoginView login = find(application, LoginView.class, null);
        assertTrue(login.isVisible());
        find(login, JTextField.class, null).setText(username);
        find(login, JPasswordField.class, null).setText("test-password");
        find(login, JButton.class, "Log In").doClick(0);
        assertTrue(find(application, MainPageView.class, null).isVisible());
    }

    private JFrame createApplication() {
        return new AppBuilder(Language.ENGLISH)
                .addSearchView()
                .addSearchUseCase()
                .addClickUseCase()
                .addFavouriteUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addCustomizeUseCase(storage())
                .addProfileUseCase()
                .addViewCustomRecipeUseCase()
                .addLogoutUseCase()
                .addMainPageView()
                .build();
    }

    private void withApplication(Consumer<JFrame> testAction) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires a graphical environment");
        SwingUtilities.invokeAndWait(() -> {
            final JFrame application = createApplication();
            try {
                testAction.accept(application);
            } finally {
                application.dispose();
            }
        });
    }

    private static <T extends Component> T find(Container parent, Class<T> type, String text) {
        final List<T> matches = new ArrayList<>();
        collect(parent, type, matches);
        for (T match : matches) {
            if (type == JTextField.class && match instanceof JPasswordField) {
                continue;
            }
            if (text == null
                    || match instanceof JButton && text.equals(((JButton) match).getText())
                    || match instanceof JLabel && text.equals(((JLabel) match).getText())) {
                return match;
            }
        }
        throw new AssertionError("Missing " + type.getSimpleName() + " " + text);
    }

    private static <T> void collect(Container parent, Class<T> type, List<T> results) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                results.add(type.cast(child));
            }
            if (child instanceof Container) {
                collect((Container) child, type, results);
            }
        }
    }
}
