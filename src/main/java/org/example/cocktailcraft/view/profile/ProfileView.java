package org.example.cocktailcraft.view.profile;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.*;

import org.example.cocktailcraft.interface_adapter.click.ClickController;
import org.example.cocktailcraft.interface_adapter.profile.ProfileState;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModel;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModelListener;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.example.cocktailcraft.view.view_custom_recipe.ViewCustomRecipeView;


public class ProfileView extends JPanel
        implements ProfileViewModelListener {

    private final ProfileViewModel profileViewModel;
    private final I18n i18n;

    private final JLabel usernameLabel = new JLabel("");
    private final JLabel errorLabel = new JLabel(" ");

    private final DefaultListModel<String> favouriteModel =
            new DefaultListModel<>();

    private final DefaultListModel<ProfileRecipeSummary>
            customRecipeModel = new DefaultListModel<>();

    private final JList<ProfileRecipeSummary> customRecipeList =
            new JList<>(customRecipeModel);

    private final JButton backButton;
    private final JButton logoutButton;

    private Runnable backAction = () -> { };
    private Runnable logoutAction = () -> { };
    private Consumer<String> viewDetailsAction = recipeId -> { };

    private ClickView clickView;
    private ClickController clickController;
    private ClickController customClickController;
    private final JPanel detailsPanel = new JPanel(new BorderLayout(10, 10));

    public ProfileView(ProfileViewModel profileViewModel) {
        this(profileViewModel, new I18n(Language.ENGLISH));
    }

    public void setClickController(ClickController clickController) {
        this.clickController = clickController;
    }

    public void setClickView(ClickView clickView) {
        this.clickView = clickView;
        detailsPanel.removeAll();
        detailsPanel.add(clickView, BorderLayout.CENTER);
        detailsPanel.revalidate();
        detailsPanel.repaint();
    }

    public void setCustomClickController(
            ClickController controller) {
        this.customClickController = controller;
    }

    public ProfileView(ProfileViewModel profileViewModel,
                       I18n i18n) {
        super(new BorderLayout(10, 10));

        this.profileViewModel = profileViewModel;
        this.i18n = i18n;

        backButton = new JButton(
                i18n.text("profile.back.to.home"));

        logoutButton = new JButton(
                i18n.text("account.logout"));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        backButton.addActionListener(
                event -> backAction.run());

        logoutButton.addActionListener(
                event -> logoutAction.run());

        profileViewModel.addListener(this);

        stateChanged();
    }

    private JPanel createHeader() {
        final JPanel header = new JPanel(
                new GridLayout(2, 1, 5, 5));

        final JLabel title = new JLabel(
                i18n.text("profile.title"),
                SwingConstants.CENTER);

        usernameLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        header.add(title);
        header.add(usernameLabel);

        return header;
    }

    private JPanel createContent() {
        final JPanel content = new JPanel(
                new BorderLayout(10, 10));

        final JList<String> favouriteList =
                new JList<>(favouriteModel);

        customRecipeList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        final DefaultListCellRenderer renderer =
                new DefaultListCellRenderer();

        customRecipeList.setCellRenderer(
                (list, value, index, isSelected, cellHasFocus) ->
                        renderer.getListCellRendererComponent(
                                list,
                                value == null ? "" : value.getRecipeName(),
                                index,
                                isSelected,
                                cellHasFocus
                        ));

        customRecipeList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int index = customRecipeList.getSelectedIndex();

                if (index >= 0 && customClickController != null) {
                    String recipeId = profileViewModel
                            .getState()
                            .getCustomRecipes()
                            .get(index)
                            .getRecipeId();

                    setClickView(clickView);

                    customClickController.execute(recipeId);
                }
            }
        });

        favouriteList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int index = favouriteList.getSelectedIndex();

                if (index >= 0 && clickController != null) {
                    String cocktailId = profileViewModel
                            .getState()
                            .getFavouriteIds()
                            .get(index);

                    setClickView(clickView);

                    clickController.execute(cocktailId);
                }
            }
        });

        final JScrollPane favouriteScroll =
                new JScrollPane(favouriteList);

        final JScrollPane customRecipeScroll =
                new JScrollPane(customRecipeList);

        favouriteScroll.setBorder(
                BorderFactory.createTitledBorder(
                        i18n.text("profile.favourites")));

        customRecipeScroll.setBorder(
                BorderFactory.createTitledBorder(
                        i18n.text("profile.custom.recipes")));

        final JPanel leftPanel = new JPanel(
                new GridLayout(2, 1, 10, 10));

        leftPanel.add(favouriteScroll);
        leftPanel.add(customRecipeScroll);

        final JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftPanel,
                detailsPanel
        );

        splitPane.setResizeWeight(0.35);

        content.add(splitPane, BorderLayout.CENTER);

        return content;
    }

    private JPanel createFooter() {
        final JPanel footer = new JPanel(
                new BorderLayout());

        final JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        buttons.add(backButton);
        buttons.add(logoutButton);

        errorLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);

        return footer;
    }

    @Override
    public void stateChanged() {
        final ProfileState state =
                profileViewModel.getState();

        usernameLabel.setText(
                i18n.text("account.username")
                        + ": " + state.getUsername());

        favouriteModel.clear();
        customRecipeModel.clear();

        for (String name : state.getFavouriteNames()) {
            favouriteModel.addElement(name);
        }

        for (ProfileRecipeSummary recipe : state.getCustomRecipes()) {
            customRecipeModel.addElement(recipe);
        }

        customRecipeList.clearSelection();

        if (state.getErrorMessage().isEmpty()) {
            errorLabel.setText(" ");
        } else {
            errorLabel.setText(
                    i18n.message(state.getErrorMessage()));
        }
    }

    private void openSelectedRecipe() {
        final ProfileRecipeSummary selectedRecipe =
                customRecipeList.getSelectedValue();

        if (selectedRecipe != null) {
            viewDetailsAction.accept(
                    selectedRecipe.getRecipeId());
        }
    }

    public void setViewDetailsAction(Consumer<String> action) {
        this.viewDetailsAction = action;
    }

    public void setBackAction(Runnable action) {
        this.backAction = action;
    }


    public void setLogoutAction(Runnable action) {
        this.logoutAction = action;
    }
}
