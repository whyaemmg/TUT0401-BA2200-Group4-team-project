package org.example.cocktailcraft.app;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.net.URI;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.data_access.CocktailJsonReader;
import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.data_access.RecipeTranslations;
import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.click.ClickPresenter;
import org.example.cocktailcraft.interface_adapter.click.ClickViewModel;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationController;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationViewModel;
import org.example.cocktailcraft.interface_adapter.search.SearchViewModel;
import org.example.cocktailcraft.use_case.click.ClickDataAccessInterface;
import org.example.cocktailcraft.use_case.click.ClickInteractor;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.ingredient_information.IngredientInformationView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.view.navigation.SidebarView;
import org.example.cocktailcraft.view.profile.ProfileView;
import org.example.cocktailcraft.view.search.SearchView;
import org.example.cocktailcraft.view.signup.SignupView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class CatalogIngredientInformationIntegrationTest {
    private static final String CUP = "/bar-assistant/data/cocktails/pimms-cup/data.json";
    private static final String MULTIPLE = "/bar-assistant/data/cocktails/missionarys-downfall/data.json";
    private static final String FIZZ = "/bar-assistant/data/cocktails/gunshop-fizz/data.json";
    private static final String UNSUPPORTED = "/bar-assistant/data/cocktails/8-amaro-sazerac/data.json";
    private static final String EXCERPT = "<html>A literal ingredient excerpt.</html>";
    private static final Instant RETRY_AT = Instant.parse("2026-12-08T12:00:00Z");

    @TempDir
    Path directory;

    private final BlockingQueue<List<String>> requests = new LinkedBlockingQueue<>();
    private final CountDownLatch release = new CountDownLatch(1);
    private final AtomicInteger callCount = new AtomicInteger();
    private JFrame frame;
    private I18n i18n;

    @BeforeEach
    void requiresAGraphicalEnvironment() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires a graphical environment");
    }

    @AfterEach
    void closeApplication() throws Exception {
        release.countDown();
        if (frame != null) {
            onEdt(() -> frame.dispose());
        }
    }

    @Test
    void showsLocalizedChoicesAndRendersPlainTextWithAttribution() throws Exception {
        build(Language.FRENCH, null);
        final CountDownLatch finished = new CountDownLatch(1);
        final Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();

        onEdt(() -> {
            assertFalse(action().isShowing());
            catalog().setSelectedIndex(2);
            assertFalse(action().isShowing());
            catalog().setSelectedIndex(0);
            assertTrue(action().isShowing());
            assertTrue(button(visibleDialogAfterClick(), "ingredient.info.lookup").isEnabled());
            final JComboBox<?> chooser = component(dialog(), JComboBox.class);
            assertEquals(2, chooser.getItemCount());
            assertEquals("Menthe", chooser.getItemAt(0));
            assertEquals("Jus d'ananas", chooser.getItemAt(1));
            chooser.setSelectedIndex(1);
            assertTrue(requests.isEmpty());
            button(dialog(), "ingredient.info.lookup").doClick(0);
            assertLabel(dialog(), i18n.text("ingredient.info.loading"));
            assertFalse(chooser.isEnabled());
            dialog().setLocation(screen.x + screen.width - dialog().getWidth(),
                    screen.y + screen.height - dialog().getHeight());
            button(dialog(), "ingredient.info.lookup").doClick(0);
            observeCompletion(finished);
        });

        assertEquals(List.of("pineapple-juice", "fr"), takeRequest());
        releaseAndAwait(finished);
        onEdt(() -> {
            assertEquals(1, callCount.get());
            final JDialog shown = dialog();
            assertTrue(screen.contains(shown.getBounds()), "The expanded article must fit on the screen.");
            assertEquals(EXCERPT, component(shown, JTextArea.class).getText());
            assertLabel(shown, i18n.text("ingredient.info.excerpt"));
            assertLabel(shown, i18n.text("ingredient.info.contributors"));
            assertLabel(shown, i18n.text("ingredient.info.revision", "42"));
            assertTrue(button(shown, "ingredient.info.source").isEnabled());
            assertTrue(button(shown, "ingredient.info.license").isEnabled());
            final List<String> fields = components(shown, JTextField.class).stream()
                    .map(JTextField::getText).collect(Collectors.toList());
            assertTrue(fields.containsAll(List.of("Jus d'ananas", "https://fr.wikipedia.org/wiki/Jus_d%27ananas",
                    "CC BY-SA 4.0", "https://creativecommons.org/licenses/by-sa/4.0/")));
            assertTrue(component(home(), ClickView.class).isShowing());
        });
    }

    @Test
    void singleIngredientUsesOnlyItsIdAndShowsNetworkFailure() throws Exception {
        build(Language.CHINESE, new IngredientInformationException(Reason.NETWORK_ERROR));
        final CountDownLatch finished = new CountDownLatch(1);

        onEdt(() -> {
            catalog().setSelectedIndex(1);
            assertFalse(component(visibleDialogAfterClick(), JComboBox.class).isShowing());
            assertLabel(dialog(), i18n.text("ingredient.info.loading"));
            observeCompletion(finished);
        });

        assertEquals(List.of("strawberry", "zh"), takeRequest());
        releaseAndAwait(finished);
        onEdt(() -> {
            assertLabel(dialog(), i18n.text("ingredient.info.network"));
            assertTrue(button(dialog(), "ingredient.info.lookup").isShowing());
            assertTrue(button(home(), "customize").isEnabled());
        });
    }

    @Test
    void ignoresAResultAfterSelectionChangesAndKeepsTheCatalogResponsive() throws Exception {
        build(Language.ENGLISH, null);
        startSingleLookup();

        final CountDownLatch finished = new CountDownLatch(1);
        onEdt(() -> {
            catalog().setSelectedIndex(0);
            assertTrue(visibleDialogs().isEmpty());
            assertFalse(action().isEnabled());
            action().doClick(0);
            assertTrue(button(home(), "customize").isEnabled());
            observeCompletion(finished);
        });
        releaseAndAwait(finished);
        onEdt(() -> {
            assertTrue(visibleDialogs().isEmpty());
            assertEquals(1, callCount.get());
            assertTrue(action().isEnabled());
            catalog().clearSelection();
            assertFalse(action().isShowing());
        });
    }

    @Test
    void ignoresAResultAfterLeavingAndReturningToTheSameSelection() throws Exception {
        build(Language.ENGLISH, null);
        startSingleLookup();

        final CountDownLatch finished = new CountDownLatch(1);
        onEdt(() -> {
            button(sidebar(), "profile").doClick(0);
            assertTrue(component(frame, ProfileView.class).isShowing());
            assertTrue(visibleDialogs().isEmpty());
            assertTrue(components(component(frame, ProfileView.class), IngredientInformationView.class).isEmpty());
            button(sidebar(), "nav.explore").doClick(0);
            assertEquals(1, catalog().getSelectedIndex());
            assertFalse(action().isEnabled());
            observeCompletion(finished);
        });
        releaseAndAwait(finished);
        onEdt(() -> {
            assertTrue(visibleDialogs().isEmpty());
            assertTrue(action().isEnabled());
            assertEquals(1, callCount.get());
        });
    }

    @Test
    void logoutAndAccountSwitchDiscardThePendingResult() throws Exception {
        build(Language.ENGLISH, null);
        startSingleLookup();

        final CountDownLatch finished = new CountDownLatch(1);
        onEdt(() -> {
            button(sidebar(), "profile").doClick(0);
            button(component(frame, ProfileView.class), "account.logout").doClick(0);
            assertTrue(component(frame, LoginView.class).isShowing());
            registerAndLogin("Other test user");
            assertEquals("Other test user", home().getCurrentUser().getName());
            assertFalse(action().isEnabled());
            observeCompletion(finished);
        });
        releaseAndAwait(finished);
        onEdt(() -> {
            assertTrue(visibleDialogs().isEmpty());
            assertTrue(action().isEnabled());
            assertEquals(1, callCount.get());
        });
    }

    @Test
    void showsLocalizedCooldownAndKeepsDetailsAvailable() throws Exception {
        build(Language.ENGLISH, new IngredientInformationException(Reason.RATE_LIMITED, RETRY_AT));
        startSingleLookup();

        final CountDownLatch finished = new CountDownLatch(1);
        onEdt(() -> observeCompletion(finished));
        releaseAndAwait(finished);
        onEdt(() -> {
            final String marker = "RETRY_TIME";
            final String pattern = i18n.text("ingredient.info.cooldown", marker);
            final String[] parts = pattern.split(marker, -1);
            assertTrue(components(dialog(), JLabel.class).stream().map(JLabel::getText).anyMatch(text ->
                    text != null && text.startsWith(parts[0]) && text.endsWith(parts[1])
                    && text.length() > parts[0].length() + parts[1].length()));
            assertTrue(component(home(), ClickView.class).isShowing());
        });
    }

    @Test
    void failedDetailsCannotReuseThePreviousSuccessfulIngredientSelection() throws Exception {
        release.countDown();
        final I18n english = new I18n(Language.ENGLISH);
        final Cocktail recipe = new CocktailJsonReader().read(CUP);
        final Cocktail missing = new Cocktail("missing", "Missing", recipe.getIngredients(), recipe.getTags());

        onEdt(() -> {
            final ClickViewModel clickModel = new ClickViewModel();
            final ClickView click = new ClickView(clickModel, english);
            final IngredientInformationViewModel ingredientModel = new IngredientInformationViewModel();
            final IngredientInformationController ingredientController = new IngredientInformationController(
                    output -> input -> { }, "lemon"::equals, ingredientModel);
            final IngredientInformationView ingredientView =
                    new IngredientInformationView(ingredientController, ingredientModel, english);
            click.setIngredientInformationView(ingredientView);
            final ClickDataAccessInterface data = new ClickDataAccessInterface() {
                @Override
                public Cocktail get(String id) {
                    return recipe;
                }

                @Override
                public boolean existsByID(String id) {
                    return recipe.getId().equals(id);
                }
            };
            final ClickController controller = new ClickController(new ClickInteractor(data,
                    new ClickPresenter(clickModel)));
            final MainPageView catalog = new MainPageView(new SearchView(new SearchViewModel(), english),
                    List.of(recipe, missing), controller,
                    click, null, null, null, english);
            final JList<?> list = component(catalog, JList.class);
            list.setSelectedIndex(0);
            assertTrue(ingredientView.isVisible());
            list.setSelectedIndex(1);
            assertFalse(ingredientView.isVisible());
            assertLabel(click, "missing: Cocktail does not exist.");
        });
    }

    private void build(Language language, IngredientInformationException failure) throws Exception {
        i18n = new I18n(language);
        final RecipeTranslations translations = new RecipeTranslations(language.getLocale().getLanguage());
        final CocktailJsonReader reader = new CocktailJsonReader(translations::translate);
        final List<Cocktail> catalog = List.of(reader.read(MULTIPLE), reader.read(FIZZ), reader.read(UNSUPPORTED));
        onEdt(() -> {
            frame = new AppBuilder(language, directory.resolve("users.json")).addSearchView()
                    .addSearchUseCase(() -> catalog)
                    .addClickUseCase((id, code) -> fetch(id, code, failure))
                    .addFavouriteUseCase().addSignupUseCase().addLoginUseCase()
                    .addCustomizeUseCase(new FileCustomRecipeDataAccessObject(directory.resolve("custom.json")))
                    .addProfileUseCase().addViewCustomRecipeUseCase().addLogoutUseCase().addMainPageView().build();
            frame.setSize(1180, 760);
            frame.setVisible(true);
            registerAndLogin("Test user");
        });
    }

    private IngredientArticle fetch(String id, String code, IngredientInformationException failure)
            throws IngredientInformationException {
        assertFalse(SwingUtilities.isEventDispatchThread());
        callCount.incrementAndGet();
        requests.add(List.of(id, code));
        try {
            if (!release.await(10, TimeUnit.SECONDS)) {
                throw new IngredientInformationException(Reason.TIMEOUT);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IngredientInformationException(Reason.INTERRUPTED);
        }
        if (failure != null) {
            throw failure;
        }
        final String title = "pineapple-juice".equals(id) ? "Jus d'ananas" : "Strawberry";
        final String sourcePath = "pineapple-juice".equals(id) ? "Jus_d%27ananas" : "Strawberry";
        return new IngredientArticle(title, EXCERPT,
                URI.create("https://" + code + ".wikipedia.org/wiki/" + sourcePath),
                "CC BY-SA 4.0", URI.create("https://creativecommons.org/licenses/by-sa/4.0/"), 42);
    }

    private void startSingleLookup() throws Exception {
        onEdt(() -> {
            catalog().setSelectedIndex(1);
            assertLabel(visibleDialogAfterClick(), i18n.text("ingredient.info.loading"));
            action().doClick(0);
        });
        assertEquals(List.of("strawberry", "en"), takeRequest());
    }

    private List<String> takeRequest() throws InterruptedException {
        final List<String> request = requests.poll(5, TimeUnit.SECONDS);
        assertNotNull(request);
        return request;
    }

    private void observeCompletion(CountDownLatch finished) {
        final JButton button = action();
        assertFalse(button.isEnabled());
        button.addPropertyChangeListener("enabled", event -> {
            if (button.isEnabled()) {
                finished.countDown();
            }
        });
    }

    private void releaseAndAwait(CountDownLatch finished) throws InterruptedException {
        release.countDown();
        assertTrue(finished.await(5, TimeUnit.SECONDS));
    }

    private void registerAndLogin(String user) {
        final LoginView login = component(frame, LoginView.class);
        final SignupView signup = component(frame, SignupView.class);
        button(login, "account.signup.title").doClick(0);
        textField(signup).setText(user);
        components(signup, JPasswordField.class).forEach(field -> field.setText("synthetic-password"));
        button(signup, "account.signup").doClick(0);
        assertTrue(login.isShowing());
        textField(login).setText(user);
        component(login, JPasswordField.class).setText("synthetic-password");
        button(login, "account.login").doClick(0);
        assertTrue(home().isShowing());
    }

    private MainPageView home() {
        return component(frame, MainPageView.class);
    }

    private JList<?> catalog() {
        return component(home(), JList.class);
    }

    private SidebarView sidebar() {
        return component(frame, SidebarView.class);
    }

    private JButton action() {
        return button(home(), "ingredient.info.action");
    }

    private JDialog visibleDialogAfterClick() {
        action().doClick(0);
        return dialog();
    }

    private JDialog dialog() {
        final List<JDialog> visible = visibleDialogs();
        assertEquals(1, visible.size());
        return visible.get(0);
    }

    private List<JDialog> visibleDialogs() {
        return Arrays.stream(frame.getOwnedWindows()).filter(JDialog.class::isInstance).filter(Component::isShowing)
                .map(JDialog.class::cast).collect(Collectors.toList());
    }

    private JButton button(Container parent, String key) {
        final String label = i18n.text(key);
        return components(parent, JButton.class).stream().filter(button -> label.equals(button.getText()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing button " + label));
    }

    private static JTextField textField(Container parent) {
        return components(parent, JTextField.class).stream().filter(field -> !(field instanceof JPasswordField))
                .findFirst().orElseThrow();
    }

    private static void assertLabel(Container parent, String label) {
        assertTrue(components(parent, JLabel.class).stream().anyMatch(item -> label.equals(item.getText())), label);
    }

    private static <T extends Component> T component(Container parent, Class<T> type) {
        return components(parent, type).stream().findFirst().orElseThrow();
    }

    private static <T extends Component> List<T> components(Container parent, Class<T> type) {
        final List<T> matches = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                matches.add(type.cast(child));
            }
            if (child instanceof Container) {
                matches.addAll(components((Container) child, type));
            }
        }
        return matches;
    }

    private static void onEdt(Runnable work) throws Exception {
        final FutureTask<Void> task = new FutureTask<>(work, null);
        SwingUtilities.invokeLater(task);
        task.get(6, TimeUnit.SECONDS);
    }
}
