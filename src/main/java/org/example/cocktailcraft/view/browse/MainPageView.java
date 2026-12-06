package org.example.cocktailcraft.view.browse;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.search.SearchState;
import org.example.cocktailcraft.interface_adapter.search.SearchViewModel;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.favourite.FavouriteView;
import org.example.cocktailcraft.view.search.SearchView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.RoundedPanel;
import org.example.cocktailcraft.view.style.Theme;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import org.example.cocktailcraft.view.style.WrapLayout;

/** Home page: search and filters on top, a grid of cocktail cards, and the selected cocktail's details. */
public class MainPageView extends JPanel {
    private static final String NO_SELECTION = "none";
    private static final String SELECTION = "selected";

    private final I18n i18n;
    private final NumberFormat percentage;
    private List<Cocktail> displayedCocktails;
    private Cocktail selectedCocktail;
    private final JButton customizeButton;
    private User currentUser;
    private final FavouriteView favouriteView;
    private final ClickView clickView;
    private final JLabel detailName = new JLabel();
    private final JPanel detailTags = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
    private final CardLayout detailCards = new CardLayout();
    private final JPanel detailContent = new JPanel(detailCards);

    public MainPageView(SearchView search, List<Cocktail> cocktails,
                        ClickController clickController, ClickView clickView, SearchViewModel searchViewModel,
                        User user, FavouriteView favouriteView) {
        this(search, cocktails, clickController, clickView, searchViewModel, user, favouriteView,
                new I18n(Language.ENGLISH));
    }

    public MainPageView(SearchView search, List<Cocktail> cocktails,
                        ClickController clickController, ClickView clickView, SearchViewModel searchViewModel,
                        User user, FavouriteView favouriteView, I18n i18n) {
        super(new BorderLayout(0, 14));
        this.i18n = i18n;
        this.currentUser = user;
        this.favouriteView = favouriteView;
        this.clickView = clickView;
        percentage = NumberFormat.getNumberInstance(i18n.getLanguage().getLocale());
        percentage.setMaximumFractionDigits(2);
        percentage.setGroupingUsed(false);
        customizeButton = new JButton(i18n.text("customize"));
        Theme.stylePrimary(customizeButton);
        displayedCocktails = List.copyOf(cocktails);
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(search, BorderLayout.NORTH);

        JPanel catalog = new JPanel(new BorderLayout(0, 8));
        catalog.setOpaque(false);
        JLabel catalogTitle = new JLabel(i18n.text("explore"));
        catalogTitle.setForeground(Theme.MUTED);
        catalogTitle.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        catalog.add(catalogTitle, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();

        for (Cocktail cocktail : cocktails) {
            model.addElement(cocktail.getName());
        }

        JList<String> cocktailList = new JList<>(model);
        cocktailList.setCellRenderer(new CocktailListCellRenderer(index -> displayedCocktails.get(index), i18n));
        cocktailList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        cocktailList.setVisibleRowCount(-1);
        cocktailList.setFixedCellWidth(CocktailListCellRenderer.CARD_WIDTH);
        cocktailList.setFixedCellHeight(CocktailListCellRenderer.CARD_HEIGHT);
        cocktailList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cocktailList.setBackground(Theme.BACKGROUND);
        cocktailList.setToolTipText("");

        cocktailList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int index = cocktailList.getSelectedIndex();
                clickView.clearCatalogIngredients();

                if (index == -1) {
                    selectedCocktail = null;
                    customizeButton.setEnabled(false);
                    if (favouriteView != null) {
                        favouriteView.setCurrentCocktail(currentUser, null);
                    }
                    showDetails();
                    return;
                }

                selectedCocktail = displayedCocktails.get(index);
                customizeButton.setEnabled(true);
                if (favouriteView != null) {
                    favouriteView.setCurrentCocktail(
                            currentUser, selectedCocktail.getId());
                }
                showDetails();
                clickController.execute(selectedCocktail.getId());
                clickView.setCatalogIngredients(selectedCocktail.getIngredients());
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

        JScrollPane gridScroll = new JScrollPane(cocktailList);
        gridScroll.setBorder(BorderFactory.createEmptyBorder());
        gridScroll.getViewport().setBackground(Theme.BACKGROUND);
        gridScroll.getVerticalScrollBar().setUnitIncrement(24);
        gridScroll.setPreferredSize(new Dimension(CocktailListCellRenderer.CARD_WIDTH * 3 + 16, 400));
        catalog.add(gridScroll, BorderLayout.CENTER);

        customizeButton.setEnabled(false);

        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);
        content.add(catalog, BorderLayout.CENTER);
        content.add(createDetailsPanel(), BorderLayout.EAST);
        add(content, BorderLayout.CENTER);
        showDetails();
    }

    private JPanel createDetailsPanel() {
        RoundedPanel detailsPanel = new RoundedPanel(new BorderLayout(0, 12), 18, 20);
        detailsPanel.setPreferredSize(new Dimension(340, 400));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        detailName.setFont(Theme.font(detailName, Font.BOLD, 22f));
        detailName.setForeground(Theme.TEXT);
        detailName.setAlignmentX(LEFT_ALIGNMENT);
        detailTags.setOpaque(false);
        detailTags.setAlignmentX(LEFT_ALIGNMENT);
        header.add(detailName);
        header.add(detailTags);
        if (favouriteView != null) {
            favouriteView.setAlignmentX(LEFT_ALIGNMENT);
            favouriteView.setMaximumSize(new Dimension(Integer.MAX_VALUE, favouriteView.getPreferredSize().height));
            header.add(favouriteView);
        }

        JPanel selected = new JPanel(new BorderLayout(0, 12));
        selected.setOpaque(false);
        selected.add(header, BorderLayout.NORTH);
        clickView.setTitleVisible(false);
        selected.add(clickView, BorderLayout.CENTER);

        JLabel hint = new JLabel(i18n.text("details.hint"), SwingConstants.CENTER);
        hint.setForeground(Theme.MUTED);
        JPanel empty = new JPanel(new BorderLayout());
        empty.setOpaque(false);
        empty.add(hint, BorderLayout.CENTER);

        detailContent.setOpaque(false);
        detailContent.add(empty, NO_SELECTION);
        detailContent.add(selected, SELECTION);
        detailsPanel.add(detailContent, BorderLayout.CENTER);
        detailsPanel.add(customizeButton, BorderLayout.SOUTH);
        return detailsPanel;
    }

    private void showDetails() {
        detailTags.removeAll();
        if (selectedCocktail == null) {
            detailCards.show(detailContent, NO_SELECTION);
            return;
        }
        detailName.setText(selectedCocktail.getName());
        Tags tags = selectedCocktail.getTags();
        for (Tags.BaseSpirit spirit : Tags.BaseSpirit.values()) {
            if (tags.getBaseSpirits().contains(spirit)) {
                detailTags.add(Theme.chip(i18n.text("spirit." + spirit.name()),
                        Theme.SPIRIT_BACKGROUND, Theme.SPIRIT_TEXT));
            }
        }
        Arrays.stream(Tags.Flavor.values()).filter(tags.getFlavors()::contains).forEach(flavor ->
                detailTags.add(Theme.chip(i18n.text("flavor." + flavor.name()),
                        Theme.FLAVOR_BACKGROUND, Theme.FLAVOR_TEXT)));
        Tags.AlcoholRange range = selectedCocktail.getAlcoholRange();
        String abv = selectedCocktail.getAbv() == null ? i18n.text("alcohol.UNKNOWN")
                : i18n.text("result.abv", percentage.format(selectedCocktail.getAbv()),
                        i18n.text("result.abv." + range.name()));
        detailTags.add(Theme.chip(abv, Theme.alcoholColor(range), Color.WHITE));
        detailTags.revalidate();
        detailTags.repaint();
        detailCards.show(detailContent, SELECTION);
    }

    public void setCurrentUser(User user) {
        closeIngredientInformation();
        this.currentUser = user;

        if (favouriteView != null) {
            final String cocktailId = selectedCocktail == null
                    ? null : selectedCocktail.getId();

            favouriteView.setCurrentCocktail(user, cocktailId);
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void closeIngredientInformation() {
        clickView.closeIngredientInformation();
    }

    public void setCustomizeAction(Consumer<Cocktail> action) {
        customizeButton.addActionListener(event -> {
            if (selectedCocktail != null) {
                action.accept(selectedCocktail);
            }
        });
    }
}
