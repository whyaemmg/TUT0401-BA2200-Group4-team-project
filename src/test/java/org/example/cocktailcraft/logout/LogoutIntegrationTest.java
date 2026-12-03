package org.example.cocktailcraft.logout;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.app.AppBuilder;
import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.view.profile.ProfileView;
import org.example.cocktailcraft.view.signup.SignupView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

public class LogoutIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void logoutNavigationTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application);

            final LoginView loginView =
                    find(application, LoginView.class, null);

            final ProfileView profileView =
                    find(application, ProfileView.class, null);

            openProfile(application);

            assertTrue(profileView.isVisible());
            assertFalse(loginView.isVisible());

            logout(profileView);

            assertTrue(loginView.isVisible());
            assertFalse(profileView.isVisible());
        });
    }

    @Test
    void loginFormClearedAfterLogoutTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application);

            final LoginView loginView =
                    find(application, LoginView.class, null);

            final ProfileView profileView =
                    find(application, ProfileView.class, null);

            final JTextField usernameField =
                    find(loginView, JTextField.class, null);

            final JPasswordField passwordField =
                    find(loginView, JPasswordField.class, null);

            usernameField.setText("Alice");
            passwordField.setText("test-password");

            openProfile(application);
            logout(profileView);

            assertTrue(loginView.isVisible());
            assertEquals("", usernameField.getText());
            assertEquals(0, passwordField.getPassword().length);
        });
    }

    @Test
    void reloginAfterLogoutTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application);

            final LoginView loginView =
                    find(application, LoginView.class, null);

            final ProfileView profileView =
                    find(application, ProfileView.class, null);

            openProfile(application);
            logout(profileView);

            assertTrue(loginView.isVisible());

            login(loginView);

            assertFalse(loginView.isVisible());

            openProfile(application);

            assertTrue(profileView.isVisible());
            assertTrue(containsLabelText(profileView, "Alice"));
        });
    }

    @Test
    void profileClearedAfterLogoutTest() throws Exception {
        withApplication(application -> {
            registerAndLogin(application);

            final ProfileView profileView =
                    find(application, ProfileView.class, null);

            openProfile(application);

            assertTrue(profileView.isVisible());
            assertTrue(containsLabelText(profileView, "Alice"));

            logout(profileView);

            assertFalse(profileView.isVisible());
            assertFalse(containsLabelText(profileView, "Alice"));
        });
    }

    private JFrame createApplication() {
        final FileCustomRecipeDataAccessObject recipeDAO =
                new FileCustomRecipeDataAccessObject(
                        tempDir.resolve("custom-recipes.json")
                );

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

        assumeFalse(GraphicsEnvironment.isHeadless());

        SwingUtilities.invokeAndWait(() -> {
            final JFrame application = createApplication();

            try {
                testAction.accept(application);
            } finally {
                application.dispose();
            }
        });
    }

    private void registerAndLogin(JFrame application) {
        final LoginView loginView =
                find(application, LoginView.class, null);

        final SignupView signupView =
                find(application, SignupView.class, null);

        assertTrue(loginView.isVisible());

        find(loginView, JButton.class, "Create an account")
                .doClick();

        assertTrue(signupView.isVisible());

        find(signupView, JTextField.class, null)
                .setText("Alice");

        setSignupPasswords(signupView);

        find(signupView, JButton.class, "Sign Up")
                .doClick();

        assertTrue(loginView.isVisible());

        login(loginView);

        assertFalse(loginView.isVisible());
    }

    private void setSignupPasswords(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JPasswordField) {
                final JPasswordField passwordField =
                        (JPasswordField) component;

                passwordField.setText("test-password");
            } else if (component instanceof Container) {
                setSignupPasswords((Container) component);
            }
        }
    }

    private void login(LoginView loginView) {
        find(loginView, JTextField.class, null)
                .setText("Alice");

        find(loginView, JPasswordField.class, null)
                .setText("test-password");

        find(loginView, JButton.class, "Log In")
                .doClick();
    }

    private void openProfile(JFrame application) {
        find(application, JButton.class, "Profile")
                .doClick();
    }

    private void logout(ProfileView profileView) {
        find(profileView, JButton.class, "Log Out")
                .doClick();
    }

    private boolean containsLabelText(
            Container container, String text) {

        for (Component component : container.getComponents()) {
            if (component instanceof JLabel) {
                final JLabel label = (JLabel) component;

                if (label.getText() != null
                        && label.getText().contains(text)) {
                    return true;
                }
            }

            if (component instanceof Container
                    && containsLabelText(
                    (Container) component, text)) {
                return true;
            }
        }

        return false;
    }

    private <T extends Component> T find(
            Container container, Class<T> type, String text) {

        final T component = findOrNull(container, type, text);

        if (component == null) {
            throw new AssertionError(
                    "Component not found: "
                            + type.getSimpleName()
                            + ", text: " + text
            );
        }

        return component;
    }

    private <T extends Component> T findOrNull(
            Container container, Class<T> type, String text) {

        for (Component component : container.getComponents()) {
            if (type.isInstance(component)) {
                boolean matches = text == null;

                if (component instanceof JButton && text != null) {
                    final JButton button = (JButton) component;
                    matches = text.equals(button.getText());
                }

                if (type == JTextField.class
                        && component instanceof JPasswordField) {
                    matches = false;
                }

                if (matches) {
                    return type.cast(component);
                }
            }

            if (component instanceof Container) {
                final T result = findOrNull(
                        (Container) component, type, text
                );

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }
}
