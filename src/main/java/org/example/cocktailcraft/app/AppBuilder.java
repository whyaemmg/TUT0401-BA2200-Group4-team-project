package org.example.cocktailcraft.app;

import org.example.cocktailcraft.data_access.CocktailJsonReader;
import org.example.cocktailcraft.data_access.RecipeTranslations;
import org.example.cocktailcraft.data_access.InMemoryUserDataAccessObject;
import org.example.cocktailcraft.data_access.FileUserDataAccessObject;
import org.example.cocktailcraft.data_access.UserDataAccess;
import org.example.cocktailcraft.data_access.InMemorySessionDataAccessObject;
import org.example.cocktailcraft.data_access.SearchCocktailDataAccessObject;
import org.example.cocktailcraft.data_access.remote.WikimediaApiClient;
import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.click.ClickPresenter;
import org.example.cocktailcraft.interface_adapter.click.ClickViewModel;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteController;
import org.example.cocktailcraft.interface_adapter.favourite.FavouritePresenter;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteViewModel;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationController;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationViewModel;
import org.example.cocktailcraft.interface_adapter.search.SearchController;
import org.example.cocktailcraft.interface_adapter.search.SearchPresenter;
import org.example.cocktailcraft.interface_adapter.search.SearchViewModel;
import org.example.cocktailcraft.use_case.click.ClickDataAccessInterface;
import org.example.cocktailcraft.use_case.click.ClickInputBoundary;
import org.example.cocktailcraft.use_case.click.ClickInteractor;
import org.example.cocktailcraft.use_case.click.ClickOutputBoundary;
import org.example.cocktailcraft.use_case.favourite.FavouriteDataAccessInterface;
import org.example.cocktailcraft.use_case.favourite.FavouriteInputBoundary;
import org.example.cocktailcraft.use_case.favourite.FavouriteInteractor;
import org.example.cocktailcraft.use_case.favourite.FavouriteOutputBoundary;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationDataAccessInterface;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationInteractor;
import org.example.cocktailcraft.use_case.search.SearchDataAccessInterface;
import org.example.cocktailcraft.use_case.search.SearchInputBoundary;
import org.example.cocktailcraft.use_case.search.SearchInteractor;
import org.example.cocktailcraft.use_case.search.SearchOutputBoundary;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.favourite.FavouriteView;
import org.example.cocktailcraft.view.ingredient_information.IngredientInformationView;
import org.example.cocktailcraft.view.search.SearchView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.navigation.SidebarView;
import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeController;
import org.example.cocktailcraft.interface_adapter.customize.CustomizePresenter;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeViewModel;
import org.example.cocktailcraft.use_case.customize.CustomizeInteractor;
import org.example.cocktailcraft.view.customize.CustomizeView;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeState;

import org.example.cocktailcraft.interface_adapter.signup.SignupController;
import org.example.cocktailcraft.interface_adapter.signup.SignupPresenter;
import org.example.cocktailcraft.interface_adapter.signup.SignupViewModel;
import org.example.cocktailcraft.use_case.signup.SignupInputBoundary;
import org.example.cocktailcraft.use_case.signup.SignupInteractor;
import org.example.cocktailcraft.use_case.signup.SignupOutputBoundary;
import org.example.cocktailcraft.view.signup.SignupView;
import org.example.cocktailcraft.interface_adapter.login.LoginController;
import org.example.cocktailcraft.interface_adapter.login.LoginPresenter;
import org.example.cocktailcraft.interface_adapter.login.LoginViewModel;
import org.example.cocktailcraft.use_case.login.LoginInputBoundary;
import org.example.cocktailcraft.use_case.login.LoginInteractor;
import org.example.cocktailcraft.use_case.login.LoginOutputBoundary;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.use_case.customize.CustomizeDataAccessInterface;

import org.example.cocktailcraft.interface_adapter.profile.ProfileController;
import org.example.cocktailcraft.interface_adapter.profile.ProfilePresenter;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModel;
import org.example.cocktailcraft.use_case.profile.ProfileInteractor;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeDataAccessInterface;
import org.example.cocktailcraft.view.profile.ProfileView;

import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeController;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipePresenter;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeState;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeViewModel;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeDataAccessInterface;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInteractor;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;

import org.example.cocktailcraft.interface_adapter.logout.LogoutController;
import org.example.cocktailcraft.interface_adapter.logout.LogoutPresenter;
import org.example.cocktailcraft.interface_adapter.logout.LogoutViewModel;
import org.example.cocktailcraft.use_case.logout.LogoutInteractor;

import java.util.List;
import java.nio.file.Path;
import java.util.function.Function;
import java.util.function.Supplier;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JPanel;
import javax.swing.JFrame;

public class AppBuilder {
    private final I18n i18n;
    private final CocktailJsonReader catalogReader;

    private final UserDataAccess userDataAccessObject;
    private final InMemorySessionDataAccessObject sessionDataAccessObject;

    private SearchViewModel searchViewModel;
    private SearchView searchView;
    private MainPageView mainPageView;
    private List<Cocktail> cocktails;
    private ClickViewModel clickViewModel;
    private ClickView clickView;
    private ClickController clickController;
    private FavouriteViewModel favouriteViewModel;
    private FavouriteView favouriteView;
    private FavouriteController favouriteController;
    private CustomizeViewModel customizeViewModel;
    private CustomizeView customizeView;

    private SignupViewModel signupViewModel;
    private SignupView signupView;

    private LoginViewModel loginViewModel;
    private LoginView loginView;

    private ProfileViewModel profileViewModel;
    private ProfileView profileView;
    private ProfileController profileController;
    private ClickViewModel profileFavouriteDetailsViewModel;
    private ProfileRecipeDataAccessInterface profileRecipeDataAccess;

    private ViewCustomRecipeViewModel viewCustomRecipeViewModel;
    private ViewCustomRecipeView viewCustomRecipeView;
    private ViewCustomRecipeController viewCustomRecipeController;
    private ViewCustomRecipeDataAccessInterface viewCustomRecipeDataAccess;

    private LogoutViewModel logoutViewModel;
    private LogoutController logoutController;

    private CardLayout cardLayout;
    private JPanel pages;
    private SidebarView sidebar;
    private String customizeReturnPage = "home";

    public AppBuilder() {
        this(Language.ENGLISH);
    }

    public AppBuilder(Language language) {
        this(language, InMemoryUserDataAccessObject::new);
    }

    public AppBuilder(Language language, Path accountFile) {
        this(language, catalog -> new FileUserDataAccessObject(accountFile, catalog));
    }

    private AppBuilder(Language language, Function<CocktailJsonReader, UserDataAccess> userStorage) {
        i18n = new I18n(language);

        RecipeTranslations translations =
                new RecipeTranslations(language.getLocale().getLanguage());

        catalogReader = new CocktailJsonReader(translations::translate);

        userDataAccessObject = userStorage.apply(catalogReader);

        sessionDataAccessObject =
                new InMemorySessionDataAccessObject();
    }

    public AppBuilder addSearchView() {
        searchViewModel = new SearchViewModel();
        searchView = new SearchView(searchViewModel, i18n);
        return this;
    }

    public AppBuilder addSearchUseCase() {
        return addSearchUseCase(new SearchCocktailDataAccessObject(catalogReader));
    }

    public AppBuilder addSearchUseCase(SearchDataAccessInterface searchDataAccessObject) {
        final SearchOutputBoundary searchOutputBoundary =
                new SearchPresenter(searchViewModel);

        final SearchInputBoundary searchInteractor =
                new SearchInteractor(searchDataAccessObject, searchOutputBoundary);

        final SearchController searchController =
                new SearchController(searchInteractor);

        searchView.setSearchController(searchController);
        searchController.clear();
        cocktails = searchViewModel.getState().getResults();
        return this;
    }

    public AppBuilder addClickUseCase() {
        return addClickUseCase(new WikimediaApiClient());
    }

    AppBuilder addClickUseCase(IngredientInformationDataAccessInterface ingredientDataAccess) {
        clickViewModel = new ClickViewModel();
        clickView = new ClickView(clickViewModel, i18n);
        final IngredientInformationViewModel ingredientViewModel = new IngredientInformationViewModel();
        final IngredientInformationController ingredientController = new IngredientInformationController(
                presenter -> new IngredientInformationInteractor(ingredientDataAccess, presenter),
                WikimediaApiClient::supportsIngredient, ingredientViewModel);
        clickView.setIngredientInformationView(
                new IngredientInformationView(ingredientController, ingredientViewModel, i18n));

        final ClickDataAccessInterface clickDataAccessObject = catalogReader;

        final ClickOutputBoundary clickOutputBoundary =
                new ClickPresenter(clickViewModel);

        final ClickInputBoundary clickInteractor =
                new ClickInteractor(clickDataAccessObject, clickOutputBoundary);

        clickController = new ClickController(clickInteractor);

        return this;
    }

    public AppBuilder addFavouriteUseCase() {
        favouriteViewModel = new FavouriteViewModel();
        favouriteView = new FavouriteView(favouriteViewModel, i18n);

        final FavouriteDataAccessInterface favouriteDataAccess =
                userDataAccessObject;

        final FavouriteOutputBoundary favouriteOutputBoundary =
                new FavouritePresenter(favouriteViewModel);

        final FavouriteInputBoundary favouriteInteractor =
                new FavouriteInteractor(
                        favouriteDataAccess,
                        favouriteOutputBoundary
                );

        favouriteController =
                new FavouriteController(favouriteInteractor);

        favouriteView.setFavouriteController(favouriteController);

        return this;
    }

    public AppBuilder addSignupUseCase() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel, i18n);

        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(signupViewModel);

        final SignupInputBoundary signupInteractor =
                new SignupInteractor(
                        userDataAccessObject,
                        signupOutputBoundary
                );

        final SignupController signupController =
                new SignupController(signupInteractor);

        signupView.setSignupController(signupController);

        return this;
    }

    public AppBuilder addLoginUseCase() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel, i18n);

        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(loginViewModel);

        final LoginInputBoundary loginInteractor =
                new LoginInteractor(
                        userDataAccessObject,
                        loginOutputBoundary,
                        sessionDataAccessObject
                );

        final LoginController loginController =
                new LoginController(loginInteractor);

        loginView.setLoginController(loginController);

        return this;
    }

    public AppBuilder addMainPageView() {
        mainPageView = new MainPageView(searchView,
                cocktails,
                clickController,
                clickView,
                searchViewModel,
                null,
                favouriteView,
                i18n);
        return this;
    }


    public AppBuilder addCustomizeUseCase() {
        return addCustomizeUseCase(
                sessionDataAccessObject::getCurrentUserId
        );
    }

    public AppBuilder addCustomizeUseCase(Supplier<String> currentUserId) {
        final FileCustomRecipeDataAccessObject dataAccess =
                new FileCustomRecipeDataAccessObject(
                        Path.of("data", "custom-recipes.json"));

        return addCustomizeUseCase(currentUserId, dataAccess);
    }

    public AppBuilder addCustomizeUseCase(
            Supplier<String> currentUserId,
            CustomizeDataAccessInterface dataAccess) {

        if (dataAccess instanceof ProfileRecipeDataAccessInterface) {
            profileRecipeDataAccess =
                    (ProfileRecipeDataAccessInterface) dataAccess;
        } else {
            profileRecipeDataAccess = null;
        }

        if (dataAccess instanceof ViewCustomRecipeDataAccessInterface) {
            viewCustomRecipeDataAccess =
                    (ViewCustomRecipeDataAccessInterface) dataAccess;
        } else {
            viewCustomRecipeDataAccess = null;
        }

        customizeViewModel = new CustomizeViewModel();

        final CustomizePresenter presenter =
                new CustomizePresenter(customizeViewModel);

        final CustomizeInteractor interactor =
                new CustomizeInteractor(dataAccess, presenter);

        final CustomizeController controller =
                new CustomizeController(interactor);

        customizeView = new CustomizeView(
                customizeViewModel,
                controller,
                currentUserId,
                i18n
        );

        return this;
    }

    public AppBuilder addCustomizeUseCase(
            CustomizeDataAccessInterface dataAccess) {

        return addCustomizeUseCase(
                sessionDataAccessObject::getCurrentUserId,
                dataAccess
        );
    }

    public AppBuilder addProfileUseCase() {
        if (profileRecipeDataAccess == null) {
            throw new IllegalStateException(
                    "Configure compatible recipe storage before Profile."
            );
        }

        profileViewModel = new ProfileViewModel();

        final ProfilePresenter profilePresenter =
                new ProfilePresenter(profileViewModel);

        final ProfileInteractor profileInteractor =
                new ProfileInteractor(
                        userDataAccessObject,
                        catalogReader,
                        profileRecipeDataAccess,
                        sessionDataAccessObject,
                        profilePresenter
                );

        profileController =
                new ProfileController(profileInteractor);

        profileView =
                new ProfileView(profileViewModel, i18n);

        profileFavouriteDetailsViewModel = new ClickViewModel();
        final ClickInteractor favouriteDetailsInteractor = new ClickInteractor(
                catalogReader, new ClickPresenter(profileFavouriteDetailsViewModel));
        profileView.setClickController(new ClickController(favouriteDetailsInteractor));
        profileView.setClickView(new ClickView(profileFavouriteDetailsViewModel, i18n));

        return this;
    }

    public AppBuilder addViewCustomRecipeUseCase() {
        if (viewCustomRecipeDataAccess == null) {
            throw new IllegalStateException(
                    "Configure compatible recipe storage "
                            + "before ViewCustomRecipe.");
        }

        viewCustomRecipeViewModel =
                new ViewCustomRecipeViewModel();

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(
                        viewCustomRecipeViewModel);

        final ViewCustomRecipeInteractor interactor =
                new ViewCustomRecipeInteractor(
                        viewCustomRecipeDataAccess,
                        sessionDataAccessObject,
                        presenter);

        viewCustomRecipeController =
                new ViewCustomRecipeController(interactor);

        viewCustomRecipeView =
                ViewCustomRecipeView.embedded(
                        viewCustomRecipeViewModel,
                        i18n);

        return this;
    }

    public AppBuilder addLogoutUseCase() {
        logoutViewModel = new LogoutViewModel();

        final LogoutPresenter logoutPresenter =
                new LogoutPresenter(logoutViewModel);

        final LogoutInteractor logoutInteractor =
                new LogoutInteractor(
                        sessionDataAccessObject,
                        logoutPresenter
                );

        logoutController = new LogoutController(logoutInteractor);

        return this;
    }

    public JFrame build() {
        final JFrame frame = new JFrame("CocktailCraft");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        cardLayout = new CardLayout();
        pages = new JPanel(cardLayout);
        sidebar = new SidebarView(i18n);

        if ((loginView == null) != (signupView == null)) {
            throw new IllegalStateException(
                    "Signup and Login must be configured together."
            );
        }

        final boolean authenticationEnabled =
                loginView != null && signupView != null;

        if (authenticationEnabled) {
            pages.add(loginView, "login");
            pages.add(signupView, "signup");
        }

        pages.add(mainPageView, "home");
        pages.add(customizeView, "customize");

        if (profileView != null) {
            if (!authenticationEnabled) {
                throw new IllegalStateException(
                        "Profile requires authentication."
                );
            }

            pages.add(profileView, "profile");
        }

        if (viewCustomRecipeView != null) {
            if (!authenticationEnabled || profileView == null) {
                throw new IllegalStateException(
                        "ViewCustomRecipe requires authentication "
                                + "and Profile.");
            }

            profileView.setCustomRecipeView(viewCustomRecipeView);
            profileView.setViewDetailsAction(viewCustomRecipeController::execute);
            profileView.setEditRecipeAction(this::editCustomRecipe);
            viewCustomRecipeViewModel.addListener(() -> {
                final ViewCustomRecipeState shown = viewCustomRecipeViewModel.getState();
                profileView.setEditableRecipe(shown.isViewSuccessful() ? shown.getRecipeId() : null);
            });
        }

        if (authenticationEnabled) {
            loginView.setSignupAction(() ->
                    showPage("signup"));

            signupView.setLoginAction(() ->
                    showPage("login"));

            signupView.setSignupSuccessAction(() ->
                    showPage("login"));

            loginView.setLoginSuccessAction(() -> {
                final String currentUserId =
                        sessionDataAccessObject.getCurrentUserId();

                final User currentUser =
                        userDataAccessObject.get(currentUserId);

                if (currentUser == null) {
                    throw new IllegalStateException(
                            "Logged-in user could not be found."
                    );
                }

                mainPageView.setCurrentUser(currentUser);
                sidebar.setSignedInUser(currentUser.getName());
                showPage("home");
            });
        }

        sidebar.setAction(SidebarView.Destination.EXPLORE, this::returnHome);

        if (profileView != null) {
            sidebar.setAction(SidebarView.Destination.PROFILE, () -> {
                openProfile();
                profileView.resetTabs();
                sidebar.setActive(SidebarView.Destination.PROFILE);
            });
            profileView.setTabChangeAction(showingRecipes -> {
                if (profileView.isVisible()) {
                    sidebar.setActive(showingRecipes
                            ? SidebarView.Destination.RECIPES : SidebarView.Destination.FAVOURITES);
                }
            });
            sidebar.setAction(SidebarView.Destination.FAVOURITES, () -> {
                openProfile();
                profileView.showFavourites();
                sidebar.setActive(SidebarView.Destination.FAVOURITES);
            });
            sidebar.setAction(SidebarView.Destination.RECIPES, () -> {
                openProfile();
                profileView.showCustomRecipes();
                sidebar.setActive(SidebarView.Destination.RECIPES);
            });

            profileView.setClearDetailsAction(() -> {
                profileFavouriteDetailsViewModel.clearState();

                if (viewCustomRecipeViewModel != null) {
                    viewCustomRecipeViewModel.clearState();
                }
            });

            profileView.setBackAction(this::returnHome);
        }

        if (logoutController != null) {
            if (!authenticationEnabled || profileView == null) {
                throw new IllegalStateException(
                        "Logout requires authentication and Profile."
                );
            }

            profileView.setLogoutAction(
                    () -> logoutController.execute()
            );

            logoutViewModel.addListener(() -> {
                if (logoutViewModel.getState().isLogoutSuccessful()) {
                    mainPageView.setCurrentUser(null);
                    sidebar.setSignedInUser(null);

                    profileViewModel.clearState();
                    profileView.resetTabs();

                    if (customizeViewModel != null) {
                        customizeViewModel.setState(new CustomizeState());
                        customizeViewModel.notifyStateChanged();
                    }

                    loginView.clearForm();

                    showPage("login");
                }
            });
        }

        mainPageView.setCustomizeAction(cocktail -> {
            CustomizeState state = new CustomizeState();

            state.setOriginalCocktailId(cocktail.getId());
            state.setName(cocktail.getName());
            state.setIngredients(cocktail.getIngredients());
            state.setInstructions(cocktail.getInstructions());

            customizeViewModel.setState(state);
            customizeViewModel.notifyStateChanged();

            customizeReturnPage = "home";
            showPage("customize");
        });

        customizeView.setCancelAction(() -> {
            customizeViewModel.setState(new CustomizeState());
            customizeViewModel.notifyStateChanged();

            if ("profile".equals(customizeReturnPage) && profileView != null) {
                openProfile();
                profileView.showCustomRecipes();
                sidebar.setActive(SidebarView.Destination.RECIPES);
            } else {
                showPage("home");
            }
        });

        final JPanel content = new JPanel(new BorderLayout());
        content.add(sidebar, BorderLayout.WEST);
        content.add(pages, BorderLayout.CENTER);
        frame.setContentPane(content);

        if (authenticationEnabled) {
            showPage("login");
        } else {
            showPage("home");
        }

        return frame;
    }

    /** Shows one page; the sidebar is only shown on pages used after signing in. */
    private void showPage(String page) {
        if (!"home".equals(page)) {
            mainPageView.closeIngredientInformation();
        }
        cardLayout.show(pages, page);
        final boolean accountPage = "login".equals(page) || "signup".equals(page);
        sidebar.setVisible(!accountPage);
        if ("home".equals(page)) {
            sidebar.setActive(SidebarView.Destination.EXPLORE);
        } else if ("profile".equals(page)) {
            sidebar.setActive(SidebarView.Destination.PROFILE);
        } else {
            sidebar.setActive(null);
        }
    }

    private void openProfile() {
        if (sessionDataAccessObject.isLoggedIn()) {
            final String currentUserId =
                    sessionDataAccessObject.getCurrentUserId();

            profileController.execute(currentUserId);

            showPage("profile");
        }
    }

    private void returnHome() {
        if (profileViewModel != null) {
            profileViewModel.clearState();
        }
        showPage("home");
    }

    /** Opens the recipe editor on a saved custom recipe that is currently shown in the profile. */
    private void editCustomRecipe(String recipeId) {
        // Load the recipe again so ownership is checked against the current session right before editing.
        viewCustomRecipeController.execute(recipeId);
        final ViewCustomRecipeState shown = viewCustomRecipeViewModel.getState();

        if (!shown.isViewSuccessful() || !recipeId.equals(shown.getRecipeId())) {
            return;
        }

        final CustomizeState state = new CustomizeState();
        state.setCustomRecipeId(recipeId);
        state.setName(shown.getRecipeName());
        state.setIngredients(shown.getIngredients());
        state.setInstructions(shown.getInstructions());

        customizeViewModel.setState(state);
        customizeViewModel.notifyStateChanged();

        customizeReturnPage = "profile";
        showPage("customize");
    }
}
