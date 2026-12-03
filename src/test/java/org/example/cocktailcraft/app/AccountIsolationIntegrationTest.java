package org.example.cocktailcraft.app;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JTextArea;
import javax.swing.JTable;
import javax.swing.DefaultListCellRenderer;

import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.view.profile.ProfileView;
import org.example.cocktailcraft.view.signup.SignupView;
import org.example.cocktailcraft.view.favourite.FavouriteView;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.example.cocktailcraft.view.customize.CustomizeView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class AccountIsolationIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void accountSwitchingTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "Alice");

            final ProfileView profile =
                    openProfile(application);

            assertTrue(containsLabelText(profile, "Alice"));
            assertFalse(containsLabelText(profile, "Bob"));

            logout(application);

            registerAndLogin(application, "Bob");

            openProfile(application);

            assertTrue(containsLabelText(profile, "Bob"));
            assertFalse(containsLabelText(profile, "Alice"));

            logout(application);

            login(application, "Alice");

            openProfile(application);

            assertTrue(containsLabelText(profile, "Alice"));
            assertFalse(containsLabelText(profile, "Bob"));
        });
    }

    @Test
    void favouriteIsolationTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "Alice");

            final MainPageView home =
                    find(application, MainPageView.class, null);

            final FavouriteView favourite =
                    find(home, FavouriteView.class, null);

            final JButton favouriteButton =
                    find(favourite, JButton.class, null);

            final JList<?> catalogList =
                    find(home, JList.class, null);

            assertTrue(catalogList.getModel().getSize() >= 2);

            catalogList.setSelectedIndex(0);

            assertEquals("♡", favouriteButton.getText());

            favouriteButton.doClick(0);

            assertEquals("♥", favouriteButton.getText());

            final ProfileView profile = openProfile(application);

            final List<String> aliceFavourites =
                    getProfileListContents(profile, 0);

            assertEquals(1, aliceFavourites.size());

            logout(application);

            registerAndLogin(application, "Bob");

            catalogList.setSelectedIndex(0);

            assertEquals("♡", favouriteButton.getText());

            openProfile(application);

            assertTrue(getProfileListContents(profile, 0).isEmpty());

            backToHome(application);

            catalogList.setSelectedIndex(1);

            assertEquals("♡", favouriteButton.getText());

            favouriteButton.doClick(0);

            assertEquals("♥", favouriteButton.getText());

            openProfile(application);

            final List<String> bobFavourites =
                    getProfileListContents(profile, 0);

            assertEquals(1, bobFavourites.size());
            assertFalse(aliceFavourites.equals(bobFavourites));

            logout(application);

            login(application, "Alice");

            openProfile(application);

            assertEquals(
                    aliceFavourites,
                    getProfileListContents(profile, 0));
        });
    }

    @Test
    void customRecipeIsolationTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "Alice");

            saveCustomRecipe(application, "Alice Test Record");

            final ProfileView profile =
                    openProfile(application);

            assertEquals(
                    List.of("Alice Test Record"),
                    getProfileListContents(profile, 1));

            logout(application);

            registerAndLogin(application, "Bob");

            openProfile(application);

            assertTrue(
                    getProfileListContents(profile, 1).isEmpty());

            backToHome(application);

            saveCustomRecipe(application, "Bob Test Record");

            openProfile(application);

            assertEquals(
                    List.of("Bob Test Record"),
                    getProfileListContents(profile, 1));

            logout(application);

            login(application, "Alice");

            openProfile(application);

            assertEquals(
                    List.of("Alice Test Record"),
                    getProfileListContents(profile, 1));
        });
    }

    @Test
    void recipeDetailsAccessControlTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "Alice");

            saveCustomRecipe(application, "Alice Test Record");

            final ProfileView profile =
                    openProfile(application);

            final ViewCustomRecipeView details =
                    openRecipeDetails(application, 0);

            assertTrue(containsLabelText(
                    details, "Alice Test Record"));

            backToProfile(application);

            logout(application);

            registerAndLogin(application, "Bob");

            openProfile(application);

            assertTrue(
                    getProfileListContents(profile, 1).isEmpty());

            assertFalse(find(profile, JButton.class,
                    "View Details").isEnabled());

            assertFalse(containsLabelText(
                    details, "Alice Test Record"));

            backToHome(application);

            saveCustomRecipe(application, "Bob Test Record");

            openProfile(application);

            openRecipeDetails(application, 0);

            assertTrue(containsLabelText(
                    details, "Bob Test Record"));

            assertFalse(containsLabelText(
                    details, "Alice Test Record"));

            backToProfile(application);

            logout(application);

            login(application, "Alice");

            openProfile(application);

            openRecipeDetails(application, 0);

            assertTrue(containsLabelText(
                    details, "Alice Test Record"));

            assertFalse(containsLabelText(
                    details, "Bob Test Record"));
        });
    }

    @Test
    void personalStateClearedTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "Alice");

            final MainPageView home =
                    find(application, MainPageView.class, null);

            final FavouriteView favourite =
                    find(home, FavouriteView.class, null);

            final JButton favouriteButton =
                    find(favourite, JButton.class, null);

            find(home, JList.class, null)
                    .setSelectedIndex(0);

            favouriteButton.doClick(0);

            assertEquals("♥", favouriteButton.getText());

            saveCustomRecipe(application, "Alice Test Record");

            final ProfileView profile =
                    openProfile(application);

            assertTrue(containsLabelText(profile, "Alice"));

            assertEquals(1,
                    getProfileListContents(profile, 0).size());

            assertEquals(1,
                    getProfileListContents(profile, 1).size());

            final ViewCustomRecipeView details =
                    openRecipeDetails(application, 0);

            assertTrue(containsLabelText(
                    details, "Alice Test Record"));

            backToProfile(application);

            logout(application);

            assertFalse(containsLabelText(profile, "Alice"));

            assertTrue(
                    getProfileListContents(profile, 0).isEmpty());

            assertTrue(
                    getProfileListContents(profile, 1).isEmpty());

            assertFalse(find(profile, JButton.class,
                    "View Details").isEnabled());

            assertFalse(containsLabelText(
                    details, "Alice Test Record"));

            assertFalse(favouriteButton.isEnabled());

            final List<JTextArea> detailsAreas =
                    new ArrayList<>();

            collectComponents(
                    details, JTextArea.class, detailsAreas);

            assertEquals(2, detailsAreas.size());

            for (JTextArea area : detailsAreas) {
                assertTrue(area.getText().isEmpty());
            }

            final CustomizeView customize =
                    find(application, CustomizeView.class, null);

            assertTrue(find(customize, JTextField.class, null)
                    .getText().isEmpty());

            assertTrue(find(customize, JTextArea.class, null)
                    .getText().isEmpty());

            assertEquals(0,
                    find(customize, JTable.class, null)
                            .getRowCount());
        });
    }

    @Test
    void reloginPreservesPersonalDataTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application, "Alice");

            final MainPageView home =
                    find(application, MainPageView.class, null);

            final FavouriteView favourite =
                    find(home, FavouriteView.class, null);

            final JButton favouriteButton =
                    find(favourite, JButton.class, null);

            final JList<?> catalogList =
                    find(home, JList.class, null);

            assertTrue(catalogList.getModel().getSize() >= 2);

            catalogList.setSelectedIndex(0);
            favouriteButton.doClick(0);

            catalogList.setSelectedIndex(1);
            favouriteButton.doClick(0);

            saveCustomRecipe(application, "First Test Record");
            saveCustomRecipe(application, "Second Test Record");

            final ProfileView profile =
                    openProfile(application);

            final List<String> originalFavourites =
                    getProfileListContents(profile, 0);

            final List<String> originalRecipes =
                    getProfileListContents(profile, 1);

            assertEquals(2, originalFavourites.size());
            assertEquals(2, originalRecipes.size());

            for (int attempt = 0; attempt < 3; attempt++) {
                logout(application);

                assertTrue(
                        getProfileListContents(profile, 0).isEmpty());

                assertTrue(
                        getProfileListContents(profile, 1).isEmpty());

                login(application, "Alice");

                openProfile(application);

                assertTrue(containsLabelText(profile, "Alice"));

                assertEquals(
                        originalFavourites,
                        getProfileListContents(profile, 0));

                assertEquals(
                        originalRecipes,
                        getProfileListContents(profile, 1));
            }

            backToHome(application);

            catalogList.setSelectedIndex(0);
            assertEquals("♥", favouriteButton.getText());

            catalogList.setSelectedIndex(1);
            assertEquals("♥", favouriteButton.getText());
        });
    }

    private JFrame createApplication() {
        final FileCustomRecipeDataAccessObject recipeDAO =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json"));

        return new AppBuilder(Language.ENGLISH)
                .addSearchView()
                .addSearchUseCase()
                .addClickUseCase()
                .addFavouriteUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addCustomizeUseCase(recipeDAO)
                .addProfileUseCase()
                .addViewCustomRecipeUseCase()
                .addLogoutUseCase()
                .addMainPageView()
                .build();
    }

    private void withApplication(
            Consumer<JFrame> testAction) throws Exception {

        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        SwingUtilities.invokeAndWait(() -> {
            final JFrame application = createApplication();

            try {
                testAction.accept(application);
            } finally {
                application.dispose();
            }
        });
    }

    private void registerAndLogin(
            JFrame application, String username) {

        registerUser(application, username);
        login(application, username);
    }

    private void registerUser(
            JFrame application, String username) {

        final LoginView login =
                find(application, LoginView.class, null);

        final SignupView signup =
                find(application, SignupView.class, null);

        assertTrue(login.isVisible());

        find(login, JButton.class, "Create an account")
                .doClick(0);

        assertTrue(signup.isVisible());

        find(signup, JTextField.class, null)
                .setText(username);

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
        assertFalse(signup.isVisible());
    }

    private void login(JFrame application, String username) {
        final LoginView login =
                find(application, LoginView.class, null);

        final MainPageView home =
                find(application, MainPageView.class, null);

        assertTrue(login.isVisible());

        find(login, JTextField.class, null)
                .setText(username);

        find(login, JPasswordField.class, null)
                .setText("test-password");

        find(login, JButton.class, "Log In")
                .doClick(0);

        assertTrue(home.isVisible());
        assertFalse(login.isVisible());
    }

    private ProfileView openProfile(JFrame application) {
        final MainPageView home =
                find(application, MainPageView.class, null);

        final ProfileView profile =
                find(application, ProfileView.class, null);

        assertTrue(home.isVisible());

        find(home, JButton.class, "Profile")
                .doClick(0);

        assertTrue(profile.isVisible());
        assertFalse(home.isVisible());

        return profile;
    }

    private void logout(JFrame application) {
        final ProfileView profile =
                find(application, ProfileView.class, null);

        final LoginView login =
                find(application, LoginView.class, null);

        assertTrue(profile.isVisible());

        find(profile, JButton.class, "Log Out")
                .doClick(0);

        assertTrue(login.isVisible());
        assertFalse(profile.isVisible());
    }

    private void backToHome(JFrame application) {
        final ProfileView profile =
                find(application, ProfileView.class, null);

        final MainPageView home =
                find(application, MainPageView.class, null);

        find(profile, JButton.class, "Back to Home")
                .doClick(0);

        assertTrue(home.isVisible());
        assertFalse(profile.isVisible());
    }

    private void saveCustomRecipe(
            JFrame application, String recordName) {

        final MainPageView home =
                find(application, MainPageView.class, null);

        final CustomizeView customize =
                find(application, CustomizeView.class, null);

        assertTrue(home.isVisible());

        find(home, JList.class, null)
                .setSelectedIndex(0);

        find(home, JButton.class, "Customize")
                .doClick(0);

        assertTrue(customize.isVisible());

        find(customize, JTextField.class, null)
                .setText(recordName);

        find(customize, JTextArea.class, null)
                .setText("Software integration test.");

        find(customize, JButton.class, "Save")
                .doClick(0);

        final I18n i18n = new I18n(Language.ENGLISH);

        assertNotNull(findOrNull(
                customize,
                JLabel.class,
                i18n.text("recipe.saved")));

        find(customize, JButton.class, "Cancel")
                .doClick(0);

        assertTrue(home.isVisible());
        assertFalse(customize.isVisible());
    }

    private ViewCustomRecipeView openRecipeDetails(
            JFrame application, int recipeIndex) {

        final ProfileView profile =
                find(application, ProfileView.class, null);

        final ViewCustomRecipeView details =
                find(application, ViewCustomRecipeView.class, null);

        assertTrue(profile.isVisible());

        final List<JList<?>> lists = new ArrayList<>();

        collectLists(profile, lists);

        assertEquals(2, lists.size());

        final JList<?> recipeList = lists.get(1);

        assertTrue(recipeIndex >= 0);
        assertTrue(recipeIndex < recipeList.getModel().getSize());

        recipeList.setSelectedIndex(recipeIndex);

        final JButton detailsButton =
                find(profile, JButton.class, "View Details");

        assertTrue(detailsButton.isEnabled());

        detailsButton.doClick(0);

        assertTrue(details.isVisible());
        assertFalse(profile.isVisible());

        return details;
    }

    private void backToProfile(JFrame application) {

        final ProfileView profile =
                find(application, ProfileView.class, null);

        final ViewCustomRecipeView details =
                find(application, ViewCustomRecipeView.class, null);

        assertTrue(details.isVisible());

        find(details, JButton.class, "Back to Profile")
                .doClick(0);

        assertTrue(profile.isVisible());
        assertFalse(details.isVisible());
    }

    private boolean containsLabelText(
            Container container, String text) {

        final List<JLabel> labels = new ArrayList<>();

        collectComponents(container, JLabel.class, labels);

        for (JLabel label : labels) {
            if (!(label instanceof DefaultListCellRenderer)
                    && label.getText() != null
                    && label.getText().contains(text)) {
                return true;
            }
        }

        return false;
    }

    private List<String> getProfileListContents(
            ProfileView profile, int listIndex) {

        final List<JList<?>> lists = new ArrayList<>();

        collectLists(profile, lists);

        assertEquals(2, lists.size());

        final JList<?> list = lists.get(listIndex);
        final List<String> contents = new ArrayList<>();

        for (int index = 0;
             index < list.getModel().getSize(); index++) {

            final Object element =
                    list.getModel().getElementAt(index);

            if (element instanceof ProfileRecipeSummary) {
                contents.add(
                        ((ProfileRecipeSummary) element)
                                .getRecipeName());
            } else {
                contents.add(element.toString());
            }
        }

        return contents;
    }

    private void collectLists(
            Container container, List<JList<?>> results) {

        for (Component component : container.getComponents()) {
            if (component instanceof JList<?>) {
                results.add((JList<?>) component);
            }

            if (component instanceof Container) {
                collectLists((Container) component, results);
            }
        }
    }

    private <T extends Component> T find(
            Container parent, Class<T> type, String text) {

        final T result = findOrNull(parent, type, text);

        assertNotNull(result,
                "Missing " + type.getSimpleName() + " " + text);

        return result;
    }

    private <T extends Component> T findOrNull(
            Container parent, Class<T> type, String text) {

        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                boolean matches = text == null;

                if (child instanceof JButton && text != null) {
                    matches = text.equals(
                            ((JButton) child).getText());
                }

                if (child instanceof JLabel && text != null) {
                    matches = text.equals(
                            ((JLabel) child).getText());
                }

                if (type == JTextField.class
                        && child instanceof JPasswordField) {
                    matches = false;
                }

                if (matches) {
                    return type.cast(child);
                }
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

    private <T extends Component> void collectComponents(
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
