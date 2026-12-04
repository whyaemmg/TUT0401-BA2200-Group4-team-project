package org.example.cocktailcraft.view.browse;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.search.SearchState;
import org.example.cocktailcraft.interface_adapter.search.SearchViewModel;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.favourite.FavouriteView;
import org.example.cocktailcraft.view.search.SearchView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import java.util.function.Consumer;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;

public class MainPageView extends JPanel {
    private List<Cocktail> displayedCocktails;
    private Cocktail selectedCocktail;
    private final JButton customizeButton;
    private final JButton profileButton;
    private Runnable profileAction;
    private User currentUser;
    private final FavouriteView favouriteView;

    public MainPageView(SearchView search, List<Cocktail> cocktails,
                        ClickController clickController, ClickView clickView, SearchViewModel searchViewModel,
                        User user, FavouriteView favouriteView) {
        this(search, cocktails, clickController, clickView, searchViewModel, user, favouriteView,
                new I18n(Language.ENGLISH));
    }

    public MainPageView(SearchView search, List<Cocktail> cocktails,
                        ClickController clickController, ClickView clickView, SearchViewModel searchViewModel,
                        User user, FavouriteView favouriteView, I18n i18n) {
        super(new BorderLayout(12, 12));
        this.currentUser = user;
        this.favouriteView = favouriteView;
        customizeButton = new JButton(i18n.text("customize"));
        displayedCocktails = List.copyOf(cocktails);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel header = new JPanel(new BorderLayout());
        header.add(search, BorderLayout.CENTER);
        profileButton = new JButton(i18n.text("profile"));
        profileButton.setEnabled(false);

        profileButton.addActionListener(event -> {
            if (currentUser != null && profileAction != null) {
                profileAction.run();
            }
        });

        header.add(profileButton, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel catalog = new JPanel(new BorderLayout());
        JLabel catalogTitle = new JLabel(i18n.text("explore"));
        catalog.add(catalogTitle, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();

        for (Cocktail cocktail : cocktails) {
            model.addElement(cocktail.getName());
        }

        JList<String> cocktailList = new JList<>(model);
        cocktailList.setCellRenderer(new CocktailListCellRenderer(index -> displayedCocktails.get(index), i18n));
        cocktailList.setToolTipText("");

        cocktailList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int index = cocktailList.getSelectedIndex();

                if (index == -1) {
                    selectedCocktail = null;
                    customizeButton.setEnabled(false);
                    if (favouriteView != null) {
                        favouriteView.setCurrentCocktail(currentUser, null);
                    }
                    return;
                }

                selectedCocktail = displayedCocktails.get(index);
                customizeButton.setEnabled(true);
                if (favouriteView != null) {
                    favouriteView.setCurrentCocktail(
                            currentUser, selectedCocktail.getId());
                }
                clickController.execute(selectedCocktail.getId());
            }
        });

        if (searchViewModel != null) {
            Runnable displaySearchState = () -> {
                SearchState state = searchViewModel.getState();
                displayedCocktails = state.getResults();
                model.clear();
                for (Cocktail cocktail : displayedCocktails) {
                    model.addElement(cocktail.getName());
                }
                if (!state.getErrorMessage().isEmpty()) {
                    catalogTitle.setText(i18n.message(state.getErrorMessage()));
                } else if (!state.isSearchPerformed()) {
                    catalogTitle.setText(i18n.text("explore"));
                } else if (state.getResults().isEmpty()) {
                    catalogTitle.setText(i18n.text("search.empty"));
                } else {
                    catalogTitle.setText(i18n.text("search.results", state.getResults().size()));
                }
            };
            searchViewModel.addListener(displaySearchState::run);
            displaySearchState.run();
        }

        catalog.add(new JScrollPane(cocktailList), BorderLayout.CENTER);

        customizeButton.setEnabled(false);

        JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));
        detailsPanel.add(clickView, BorderLayout.CENTER);
        if (favouriteView != null) {
            detailsPanel.add(favouriteView, BorderLayout.NORTH);
        }
        detailsPanel.add(customizeButton, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                catalog,
                detailsPanel
        );

        add(splitPane, BorderLayout.CENTER);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;

        profileButton.setEnabled(
                user != null && profileAction != null);

        if (favouriteView != null) {
            final String cocktailId = selectedCocktail == null
                    ? null : selectedCocktail.getId();

            favouriteView.setCurrentCocktail(user, cocktailId);
        }
    }

    public void setProfileAction(Runnable action) {
        this.profileAction = action;

        profileButton.setEnabled(
                currentUser != null && action != null);
    }

    public void setCustomizeAction(Consumer<Cocktail> action) {
        customizeButton.addActionListener(event -> {
            if (selectedCocktail != null) {
                action.accept(selectedCocktail);
            }
        });
    }
}
