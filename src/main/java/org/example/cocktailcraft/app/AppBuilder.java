package org.example.cocktailcraft.app;

import org.example.cocktailcraft.data_access.CocktailJsonReader;
import org.example.cocktailcraft.data_access.RecipeTranslations;
import org.example.cocktailcraft.data_access.InMemoryUserDataAccessObject;
import org.example.cocktailcraft.data_access.InMemorySessionDataAccessObject;
import org.example.cocktailcraft.data_access.SearchCocktailDataAccessObject;
import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.click.ClickPresenter;
import org.example.cocktailcraft.interface_adapter.click.ClickViewModel;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteController;
import org.example.cocktailcraft.interface_adapter.favourite.FavouritePresenter;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteViewModel;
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
import org.example.cocktailcraft.use_case.search.SearchDataAccessInterface;
import org.example.cocktailcraft.use_case.search.SearchInputBoundary;
import org.example.cocktailcraft.use_case.search.SearchInteractor;
import org.example.cocktailcraft.use_case.search.SearchOutputBoundary;
import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.favourite.FavouriteView;
import org.example.cocktailcraft.view.search.SearchView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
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
import java.util.function.Supplier;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JFrame;

public class AppBuilder {
    private final I18n i18n;
    private final CocktailJsonReader catalogReader;

    private final InMemoryUserDataAccessObject userDataAccessObject;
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
    private ProfileRecipeDataAccessInterface profileRecipeDataAccess;

    private ViewCustomRecipeViewModel viewCustomRecipeViewModel;
    private ViewCustomRecipeView viewCustomRecipeView;
    private ViewCustomRecipeController viewCustomRecipeController;
    private ViewCustomRecipeDataAccessInterface viewCustomRecipeDataAccess;

    private LogoutViewModel logoutViewModel;
    private LogoutController logoutController;

    private FileCustomRecipeDataAccessObject customRecipeDataAccessObject;
    private ClickController customClickController;

    public AppBuilder() {
        this(Language.ENGLISH);
    }

    public AppBuilder(Language language) {
        i18n = new I18n(language);

        RecipeTranslations translations =
                new RecipeTranslations(language.getLocale().getLanguage());

        catalogReader = new CocktailJsonReader(translations::translate);

        userDataAccessObject =
                new InMemoryUserDataAccessObject(catalogReader);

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
        clickViewModel = new ClickViewModel();
        clickView = new ClickView(clickViewModel, i18n);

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
        favouriteView = new FavouriteView(favouriteViewModel);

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
        customRecipeDataAccessObject =
                new FileCustomRecipeDataAccessObject(
                        Path.of("data", "custom-recipes.json"));

        final FileCustomRecipeDataAccessObject dataAccess =
                customRecipeDataAccessObject;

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

        profileView.setClickController(clickController);
        profileView.setClickView(
                new ClickView(clickViewModel, i18n)
        );
        final ClickInputBoundary customClickInteractor =
                new ClickInteractor(
                        (ClickDataAccessInterface) customRecipeDataAccessObject,
                        new ClickPresenter(clickViewModel)
                );

        customClickController =
                new ClickController(customClickInteractor);

        profileView.setCustomClickController(customClickController);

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
                new ViewCustomRecipeView(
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

        final CardLayout cardLayout = new CardLayout();
        final JPanel pages = new JPanel(cardLayout);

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

            pages.add(viewCustomRecipeView, "recipeDetails");
        }

        if (authenticationEnabled) {
            loginView.setSignupAction(() ->
                    cardLayout.show(pages, "signup"));

            signupView.setLoginAction(() ->
                    cardLayout.show(pages, "login"));

            signupView.setSignupSuccessAction(() ->
                    cardLayout.show(pages, "login"));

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
                cardLayout.show(pages, "home");
            });
        }

        if (profileView != null) {
            mainPageView.setProfileAction(() -> {
                if (sessionDataAccessObject.isLoggedIn()) {
                    final String currentUserId =
                            sessionDataAccessObject.getCurrentUserId();

                    clickViewModel.clearState();

                    profileController.execute(currentUserId);

                    cardLayout.show(pages, "profile");
                }
            });

            profileView.setBackAction(() ->
                    cardLayout.show(pages, "home"));
        }

        if (viewCustomRecipeView != null) {
            profileView.setViewDetailsAction(recipeId -> {
                if (sessionDataAccessObject.isLoggedIn()) {
                    viewCustomRecipeViewModel.clearState();

                    viewCustomRecipeController.execute(recipeId);

                    cardLayout.show(pages, "recipeDetails");
                }
            });

            viewCustomRecipeView.setBackAction(() -> {
                viewCustomRecipeViewModel.clearState();

                if (sessionDataAccessObject.isLoggedIn()) {
                    final String currentUserId =
                            sessionDataAccessObject.getCurrentUserId();

                    profileController.execute(currentUserId);

                    cardLayout.show(pages, "profile");
                } else {
                    profileViewModel.clearState();

                    cardLayout.show(pages, "login");
                }
            });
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

                    profileViewModel.clearState();

                    if (viewCustomRecipeViewModel != null) {
                        viewCustomRecipeViewModel.clearState();
                    }

                    if (customizeViewModel != null) {
                        customizeViewModel.setState(new CustomizeState());
                        customizeViewModel.notifyStateChanged();
                    }

                    loginView.clearForm();

                    cardLayout.show(pages, "login");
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

            cardLayout.show(pages, "customize");
        });

        customizeView.setCancelAction(() -> {
            customizeViewModel.setState(new CustomizeState());
            customizeViewModel.notifyStateChanged();

            cardLayout.show(pages, "home");
        });

        final JPanel content = new JPanel(new BorderLayout());
        content.add(pages, BorderLayout.CENTER);
        content.add(new JLabel(i18n.text("language.current", i18n.getLanguage())), BorderLayout.SOUTH);
        frame.setContentPane(content);

        if (authenticationEnabled) {
            cardLayout.show(pages, "login");
        } else {
            cardLayout.show(pages, "home");
        }

        return frame;
    }
}
