package org.example.cocktailcraft.app;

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
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JTextArea;
import javax.swing.JTable;
import javax.swing.DefaultListCellRenderer;

import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.click.ClickView;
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
            saveCustomRecipe(application, "Alice Second Record");

            final ProfileView profile = openProfile(application);
            final ViewCustomRecipeView details = openRecipeDetails(profile, 0);
            assertRecipeDetails(details, "Alice Test Record", "Alice Second Record");

            logout(application);
            registerAndLogin(application, "Bob");
            openProfile(application);

            assertTrue(getProfileListContents(profile, 1).isEmpty());
            assertTrue(getProfileList(profile, 1).isSelectionEmpty());
            assertFalse(details.isVisible());
            assertFalse(containsLabelText(details, "Alice Test Record"));
            assertBlankDetails(details);

            backToHome(application);
            saveCustomRecipe(application, "Bob Test Record");
            openProfile(application);
            openRecipeDetails(profile, 0);
            assertRecipeDetails(details, "Bob Test Record", "Alice Test Record");

            logout(application);
            login(application, "Alice");
            openProfile(application);
            openRecipeDetails(profile, 0);
            assertRecipeDetails(details, "Alice Test Record", "Bob Test Record");

            changeStoredOwner((ProfileRecipeSummary) getProfileList(profile, 1).getModel().getElementAt(1));
            openRecipeDetails(profile, 1);
            assertNotNull(find(details, JLabel.class, "Recipe not found or access denied."));
            assertFalse(containsLabelText(details, "Alice Test Record"));
            assertFalse(containsLabelText(details, "Alice Second Record"));
            assertBlankDetails(details);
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

            final ViewCustomRecipeView details = openRecipeDetails(profile, 0);
            assertRecipeDetails(details, "Alice Test Record", "Bob Test Record");

            final ClickView favouriteDetails = find(profile, ClickView.class, null);
            getProfileList(profile, 0).setSelectedIndex(0);
            assertTrue(favouriteDetails.isVisible());
            assertFalse(getDetailsAreas(favouriteDetails).get(0).getText().isEmpty());
            assertTrue(getProfileList(profile, 1).isSelectionEmpty());
            assertFalse(details.isVisible());
            assertFalse(containsLabelText(details, "Alice Test Record"));
            assertBlankDetails(details);

            openRecipeDetails(profile, 0);
            assertRecipeDetails(details, "Alice Test Record", "Bob Test Record");
            assertTrue(getProfileList(profile, 0).isSelectionEmpty());
            assertFalse(favouriteDetails.isVisible());
            assertBlankDetails(favouriteDetails);

            logout(application);

            assertFalse(containsLabelText(profile, "Alice"));
            assertTrue(getProfileListContents(profile, 0).isEmpty());
            assertTrue(getProfileListContents(profile, 1).isEmpty());
            assertTrue(getProfileList(profile, 0).isSelectionEmpty());
            assertTrue(getProfileList(profile, 1).isSelectionEmpty());
            assertFalse(details.isVisible());
            assertFalse(containsLabelText(details, "Alice Test Record"));
            assertBlankDetails(details);
            assertBlankDetails(favouriteDetails);
            assertFalse(favouriteButton.isEnabled());
            assertFalse(find(application, JButton.class, "Profile").isEnabled());

            final LoginView login = find(application, LoginView.class, null);
            assertTrue(find(login, JTextField.class, null).getText().isEmpty());
            assertEquals(0, find(login, JPasswordField.class, null).getPassword().length);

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

    @Test
    void accountsAndPersonalDataSurviveApplicationRestart() throws Exception {
        final Path accountFile = tempDir.resolve("users.json");
        final List<String> savedFavourites = new ArrayList<>();

        withApplication(accountFile, application -> {
            registerAndLogin(application, "Alice");
            favouriteAt(application, 1);
            favouriteAt(application, 0);
            saveCustomRecipe(application, "Alice Restart Recipe");
            final ProfileView profile = openProfile(application);
            savedFavourites.addAll(getProfileListContents(profile, 0));
            assertEquals(2, savedFavourites.size());
            assertEquals(List.of("Alice Restart Recipe"), getProfileListContents(profile, 1));

            logout(application);
            registerAndLogin(application, "Bob");
            favouriteAt(application, 2);
            final ProfileView bobProfile = openProfile(application);
            assertEquals(1, getProfileListContents(bobProfile, 0).size());
            assertTrue(getProfileListContents(bobProfile, 1).isEmpty());
        });

        withApplication(accountFile, application -> {
            final MainPageView home = find(application, MainPageView.class, null);
            assertTrue(find(application, LoginView.class, null).isVisible());
            assertFalse(home.isVisible());
            assertFalse(find(application, JButton.class, "Profile").isEnabled());

            login(application, "Bob");
            final ProfileView profile = openProfile(application);
            final List<String> bobFavourites = getProfileListContents(profile, 0);
            assertEquals(1, bobFavourites.size());
            assertFalse(savedFavourites.contains(bobFavourites.get(0)));
            assertTrue(getProfileListContents(profile, 1).isEmpty());

            logout(application);
            login(application, "Alice");
            openProfile(application);
            assertEquals(savedFavourites, getProfileListContents(profile, 0));
            assertEquals(List.of("Alice Restart Recipe"), getProfileListContents(profile, 1));
            final ViewCustomRecipeView details = openRecipeDetails(profile, 0);
            assertRecipeDetails(details, "Alice Restart Recipe", "Bob");
        });
    }

    private void favouriteAt(JFrame application, int index) {
        final MainPageView home = find(application, MainPageView.class, null);
        find(home, JList.class, null).setSelectedIndex(index);
        final FavouriteView favourite = find(home, FavouriteView.class, null);
        final JButton button = find(favourite, JButton.class, null);
        assertEquals("♡", button.getText());
        button.doClick(0);
        assertEquals("♥", button.getText());
    }

    private JFrame createApplication(Path accountFile) {
        final FileCustomRecipeDataAccessObject recipeDAO =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json"));

        final AppBuilder builder = accountFile == null
                ? new AppBuilder(Language.ENGLISH) : new AppBuilder(Language.ENGLISH, accountFile);
        return builder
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
        withApplication(null, testAction);
    }

    private void withApplication(Path accountFile, Consumer<JFrame> testAction) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        SwingUtilities.invokeAndWait(() -> {
            final JFrame application = createApplication(accountFile);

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

        find(application, JButton.class, "Profile")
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

    private ViewCustomRecipeView openRecipeDetails(ProfileView profile, int recipeIndex) {
        assertTrue(profile.isVisible());

        final JList<?> recipeList = getProfileList(profile, 1);
        assertTrue(recipeIndex >= 0);
        assertTrue(recipeIndex < recipeList.getModel().getSize());
        recipeList.setSelectedIndex(recipeIndex);

        final ViewCustomRecipeView details = find(profile, ViewCustomRecipeView.class, null);
        assertTrue(details.isVisible());
        assertTrue(profile.isVisible());
        return details;
    }

    private void assertRecipeDetails(ViewCustomRecipeView details, String name, String otherName) {
        assertNotNull(find(details, JLabel.class, "Recipe Name: " + name));
        assertFalse(containsLabelText(details, otherName));
        final List<JTextArea> areas = getDetailsAreas(details);
        assertFalse(areas.get(0).getText().isBlank());
        assertEquals("Software integration test.", areas.get(1).getText());
    }

    private List<JTextArea> getDetailsAreas(Container details) {
        final List<JTextArea> areas = new ArrayList<>();
        collectComponents(details, JTextArea.class, areas);
        assertEquals(2, areas.size());
        return areas;
    }

    private void assertBlankDetails(Container details) {
        for (JTextArea area : getDetailsAreas(details)) {
            assertEquals("", area.getText());
        }
    }

    private void changeStoredOwner(ProfileRecipeSummary summary) {
        final FileCustomRecipeDataAccessObject storage =
                new FileCustomRecipeDataAccessObject(tempDir.resolve("custom-recipes.json"));

        try {
            final CustomRecipe recipe = storage.findById(summary.getRecipeId()).orElseThrow();
            storage.save(new CustomRecipe(
                    recipe.getId(), "other-owner", recipe.getOriginalCocktailId(),
                    recipe.getName(), recipe.getIngredients(), "Another owner's private instructions."));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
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

        final JList<?> list = getProfileList(profile, listIndex);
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

    private JList<?> getProfileList(ProfileView profile, int listIndex) {
        final List<JList<?>> lists = new ArrayList<>();
        collectLists(profile, lists);
        assertEquals(2, lists.size());
        return lists.get(listIndex);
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
