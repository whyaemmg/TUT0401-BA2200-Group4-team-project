package org.example.cocktailcraft.view.profile;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.profile.ProfileState;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModel;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModelListener;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.example.cocktailcraft.view.style.RoundedPanel;
import org.example.cocktailcraft.view.style.Theme;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;


public class ProfileView extends JPanel
        implements ProfileViewModelListener {

    private static final String EMPTY_DETAILS = "empty";
    private static final String FAVOURITE_DETAILS = "favourite";
    private static final String CUSTOM_RECIPE_DETAILS = "customRecipe";
    private static final int FAVOURITES_TAB = 0;
    private static final int RECIPES_TAB = 1;

    private final ProfileViewModel profileViewModel;
    private final I18n i18n;

    private final JLabel nameLabel = new JLabel("");
    private final JLabel usernameLabel = new JLabel("");
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel avatar = new AvatarLabel();
    private final JLabel favouriteCount = new JLabel("0");
    private final JLabel recipeCount = new JLabel("0");

    private final DefaultListModel<String> favouriteModel =
            new DefaultListModel<>();

    private final DefaultListModel<ProfileRecipeSummary>
            customRecipeModel = new DefaultListModel<>();

    private final JList<String> favouriteList = new JList<>(favouriteModel);

    private final JList<ProfileRecipeSummary> customRecipeList =
            new JList<>(customRecipeModel);

    private final JTabbedPane tabs = new JTabbedPane();
    private final JButton backButton;
    private final JButton logoutButton;
    private final JButton editButton;

    private Runnable backAction = () -> { };
    private Runnable logoutAction = () -> { };
    private Consumer<String> viewDetailsAction = recipeId -> { };
    private Consumer<String> editRecipeAction;
    private String editableRecipeId;
    private Consumer<Boolean> tabChangeAction = showingRecipes -> { };

    private Runnable clearDetailsAction = () -> { };

    private ClickController clickController;
    private ClickView favouriteDetailsView;
    private final CardLayout detailsLayout = new CardLayout();
    private final JPanel detailsPanel = new JPanel(detailsLayout);

    public ProfileView(ProfileViewModel profileViewModel) {
        this(profileViewModel, new I18n(Language.ENGLISH));
    }

    public void setClickController(ClickController clickController) {
        this.clickController = clickController;
    }

    public void setClickView(ClickView clickView) {
        favouriteDetailsView = clickView;
        detailsPanel.add(clickView, FAVOURITE_DETAILS);
        detailsLayout.show(detailsPanel, EMPTY_DETAILS);
    }

    public void setCustomRecipeView(ViewCustomRecipeView customRecipeView) {
        detailsPanel.add(customRecipeView, CUSTOM_RECIPE_DETAILS);
        detailsLayout.show(detailsPanel, EMPTY_DETAILS);
    }

    public void setClearDetailsAction(Runnable action) {
        clearDetailsAction = action;
    }

    public ProfileView(ProfileViewModel profileViewModel,
                       I18n i18n) {
        super(new BorderLayout(0, 16));

        this.profileViewModel = profileViewModel;
        this.i18n = i18n;

        backButton = new JButton(
                i18n.text("profile.back.to.home"));

        logoutButton = new JButton(
                i18n.text("account.logout"));

        editButton = new JButton(i18n.text("profile.edit"));

        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                20, 24, 20, 24));

        final JLabel hint = new JLabel(i18n.text("profile.details.hint"), SwingConstants.CENTER);
        hint.setForeground(Theme.MUTED);
        detailsPanel.setOpaque(false);
        detailsPanel.add(hint, EMPTY_DETAILS);

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        backButton.addActionListener(
                event -> backAction.run());

        logoutButton.addActionListener(
                event -> logoutAction.run());

        editButton.addActionListener(event -> {
            final ProfileRecipeSummary recipe = customRecipeList.getSelectedValue();
            if (recipe != null && editRecipeAction != null) {
                editRecipeAction.accept(recipe.getRecipeId());
            }
        });

        profileViewModel.addListener(this);

        stateChanged();
    }

    private JPanel createHeader() {
        final RoundedPanel header = new RoundedPanel(new BorderLayout(20, 0), 18, 20);

        final JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));

        final JLabel title = new JLabel(i18n.text("profile.title"));
        title.setForeground(Theme.MUTED);
        title.setFont(Theme.font(title, Font.BOLD, 12f));
        nameLabel.setFont(Theme.font(nameLabel, Font.BOLD, 24f));
        nameLabel.setForeground(Theme.TEXT);
        usernameLabel.setForeground(Theme.MUTED);
        identity.add(title);
        identity.add(nameLabel);
        identity.add(usernameLabel);
        errorLabel.setForeground(Theme.DANGER);
        identity.add(errorLabel);

        final JPanel left = new JPanel(new BorderLayout(18, 0));
        left.setOpaque(false);
        left.add(avatar, BorderLayout.WEST);
        left.add(identity, BorderLayout.CENTER);

        final JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        stats.setOpaque(false);
        stats.add(statBox(favouriteCount, i18n.text("profile.stat.favourites")));
        stats.add(statBox(recipeCount, i18n.text("profile.stat.recipes")));
        Theme.styleLink(backButton);
        Theme.styleOutline(logoutButton, Theme.DANGER);
        final JPanel actions = new JPanel(new GridLayout(2, 1, 0, 6));
        actions.setOpaque(false);
        actions.add(logoutButton);
        actions.add(backButton);
        stats.add(actions);

        header.add(left, BorderLayout.CENTER);
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private static JComponent statBox(JLabel value, String caption) {
        final RoundedPanel box = new RoundedPanel(new BorderLayout(0, 2), 12, 10);
        box.setBackground(Theme.BACKGROUND);
        box.setBorderColor(Theme.BACKGROUND, 0);
        value.setFont(Theme.font(value, Font.BOLD, 22f));
        value.setForeground(Theme.TEXT);
        value.setHorizontalAlignment(SwingConstants.CENTER);
        final JLabel label = new JLabel(caption, SwingConstants.CENTER);
        label.setForeground(Theme.MUTED);
        label.setFont(Theme.font(label, Font.PLAIN, 12f));
        box.add(value, BorderLayout.CENTER);
        box.add(label, BorderLayout.SOUTH);
        box.setPreferredSize(new Dimension(Math.max(96, label.getPreferredSize().width + 28), 70));
        return box;
    }

    private JPanel createContent() {
        final JPanel content = new JPanel(
                new BorderLayout(18, 0));
        content.setOpaque(false);

        favouriteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        customRecipeList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        favouriteList.setCellRenderer(new ProfileListRenderer("♥", i18n.text("profile.view.details")));
        customRecipeList.setCellRenderer(new ProfileListRenderer("✎", i18n.text("profile.view.details")));
        for (JList<?> list : new JList<?>[] {favouriteList, customRecipeList}) {
            list.setBackground(Theme.BACKGROUND);
            list.setFixedCellHeight(64);
        }

        customRecipeList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                final ProfileRecipeSummary recipe = customRecipeList.getSelectedValue();
                updateEditButton();

                if (recipe != null) {
                    favouriteList.clearSelection();
                    tabs.setSelectedIndex(RECIPES_TAB);
                    clearDetailsAction.run();
                    viewDetailsAction.accept(recipe.getRecipeId());
                    detailsLayout.show(detailsPanel, CUSTOM_RECIPE_DETAILS);
                } else if (favouriteList.isSelectionEmpty()) {
                    clearDetails();
                }
            }
        });

        favouriteList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                final int index = favouriteList.getSelectedIndex();

                if (index >= 0 && clickController != null) {
                    customRecipeList.clearSelection();
                    tabs.setSelectedIndex(FAVOURITES_TAB);
                    clearDetailsAction.run();
                    if (favouriteDetailsView != null) {
                        favouriteDetailsView.setTitle(favouriteModel.get(index));
                    }
                    clickController.execute(profileViewModel.getState().getFavouriteIds().get(index));
                    detailsLayout.show(detailsPanel, FAVOURITE_DETAILS);
                } else if (customRecipeList.isSelectionEmpty()) {
                    clearDetails();
                }
            }
        });

        final JPanel recipesTab = new JPanel(new BorderLayout(0, 10));
        recipesTab.setOpaque(false);
        recipesTab.add(listScroll(customRecipeList), BorderLayout.CENTER);
        final JPanel recipeActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        recipeActions.setOpaque(false);
        Theme.stylePrimary(editButton);
        editButton.setEnabled(false);
        recipeActions.add(editButton);
        recipesTab.add(recipeActions, BorderLayout.SOUTH);

        tabs.putClientProperty("JTabbedPane.tabType", "underlined");
        tabs.setFont(Theme.font(tabs, Font.BOLD, 14f));
        tabs.addTab(i18n.text("profile.favourites"), listScroll(favouriteList));
        tabs.addTab(i18n.text("profile.custom.recipes"), recipesTab);
        tabs.addChangeListener(event -> {
            final boolean showingRecipes = tabs.getSelectedIndex() == RECIPES_TAB;
            // Leaving a tab drops its selection so the details panel never shows an item from a hidden list.
            if (showingRecipes) {
                favouriteList.clearSelection();
            } else {
                customRecipeList.clearSelection();
            }
            if (favouriteList.isSelectionEmpty() && customRecipeList.isSelectionEmpty()) {
                clearDetails();
            }
            tabChangeAction.accept(showingRecipes);
        });

        final RoundedPanel details = new RoundedPanel(new BorderLayout(), 18, 20);
        details.setPreferredSize(new Dimension(380, 300));
        details.add(detailsPanel, BorderLayout.CENTER);

        content.add(tabs, BorderLayout.CENTER);
        content.add(details, BorderLayout.EAST);

        return content;
    }

    private static JScrollPane listScroll(JList<?> list) {
        final JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        return scroll;
    }

    @Override
    public void stateChanged() {
        final ProfileState state =
                profileViewModel.getState();

        nameLabel.setText(state.getUsername().isEmpty() ? " " : state.getUsername());
        avatar.setText(state.getUsername().isEmpty() ? "?"
                : state.getUsername().substring(0, 1).toUpperCase(i18n.getLanguage().getLocale()));

        usernameLabel.setText(
                i18n.text("account.username")
                        + ": " + state.getUsername());

        favouriteList.clearSelection();
        customRecipeList.clearSelection();
        clearDetails();

        favouriteModel.clear();
        customRecipeModel.clear();

        for (String name : state.getFavouriteNames()) {
            favouriteModel.addElement(name);
        }

        for (ProfileRecipeSummary recipe : state.getCustomRecipes()) {
            customRecipeModel.addElement(recipe);
        }

        favouriteCount.setText(String.valueOf(favouriteModel.size()));
        recipeCount.setText(String.valueOf(customRecipeModel.size()));
        tabs.setTitleAt(FAVOURITES_TAB, i18n.text("profile.favourites") + " (" + favouriteModel.size() + ")");
        tabs.setTitleAt(RECIPES_TAB, i18n.text("profile.custom.recipes") + " (" + customRecipeModel.size() + ")");

        if (state.getErrorMessage().isEmpty()) {
            errorLabel.setText(" ");
        } else {
            errorLabel.setText(
                    i18n.message(state.getErrorMessage()));
        }
    }

    private void clearDetails() {
        clearDetailsAction.run();
        detailsLayout.show(detailsPanel, EMPTY_DETAILS);
    }

    /** Opens the favourites tab, for example from the sidebar. */
    public void showFavourites() {
        tabs.setSelectedIndex(FAVOURITES_TAB);
    }

    /** Opens the custom recipes tab, for example from the sidebar. */
    public void showCustomRecipes() {
        tabs.setSelectedIndex(RECIPES_TAB);
    }

    public void setViewDetailsAction(Consumer<String> action) {
        this.viewDetailsAction = action;
    }

    /** Called with the selected custom recipe's id when the user presses "Edit recipe". */
    public void setEditRecipeAction(Consumer<String> action) {
        this.editRecipeAction = action;
        updateEditButton();
    }

    /**
     * Records which custom recipe's details were loaded successfully (null when none or when loading failed).
     * Editing is only offered for that recipe while it is selected.
     */
    public void setEditableRecipe(String recipeId) {
        this.editableRecipeId = recipeId;
        updateEditButton();
    }

    private void updateEditButton() {
        final ProfileRecipeSummary recipe = customRecipeList.getSelectedValue();
        editButton.setEnabled(editRecipeAction != null && recipe != null
                && recipe.getRecipeId().equals(editableRecipeId));
    }

    /** Called with true when the custom recipes tab becomes visible and false for the favourites tab. */
    public void setTabChangeAction(Consumer<Boolean> action) {
        this.tabChangeAction = action;
    }

    /** Returns to the first tab with nothing selected, for example after logging out. */
    public void resetTabs() {
        favouriteList.clearSelection();
        customRecipeList.clearSelection();
        tabs.setSelectedIndex(FAVOURITES_TAB);
        clearDetails();
    }

    public boolean isShowingCustomRecipes() {
        return tabs.getSelectedIndex() == RECIPES_TAB;
    }

    public void setBackAction(Runnable action) {
        this.backAction = action;
    }


    public void setLogoutAction(Runnable action) {
        this.logoutAction = action;
    }

    /** A filled circle showing the first letter of the username. */
    private static final class AvatarLabel extends JLabel {
        AvatarLabel() {
            super("?", SwingConstants.CENTER);
            setPreferredSize(new Dimension(72, 72));
            setForeground(Color.WHITE);
            setFont(Theme.font(this, Font.BOLD, 30f));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Theme.PRIMARY);
            final int size = Math.min(getWidth(), getHeight());
            g.fillOval((getWidth() - size) / 2, (getHeight() - size) / 2, size, size);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
