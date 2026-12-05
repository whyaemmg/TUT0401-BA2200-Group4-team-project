package org.example.cocktailcraft.view.view_custom_recipe;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeState;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeViewModel;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeViewModelListener;
import org.example.cocktailcraft.view.click.ClickView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.ScrollablePanel;
import org.example.cocktailcraft.view.style.Theme;

import org.example.cocktailcraft.entity.RecipeIngredient;

public class ViewCustomRecipeView extends JPanel
        implements ViewCustomRecipeViewModelListener {

    private final ViewCustomRecipeViewModel viewModel;
    private final I18n i18n;
    private final boolean embedded;

    private final JLabel recipeNameLabel = new JLabel("");
    private final JLabel errorLabel = new JLabel();

    private final JTextArea ingredientsArea = new JTextArea();
    private final JTextArea instructionsArea;

    private Runnable backAction = () -> { };

    public ViewCustomRecipeView(
            ViewCustomRecipeViewModel viewModel) {
        this(viewModel, new I18n(Language.ENGLISH));
    }

    public ViewCustomRecipeView(
            ViewCustomRecipeViewModel viewModel,
            I18n i18n) {

        this(viewModel, i18n, false);
    }

    public static ViewCustomRecipeView embedded(
            ViewCustomRecipeViewModel viewModel, I18n i18n) {
        return new ViewCustomRecipeView(viewModel, i18n, true);
    }

    private ViewCustomRecipeView(
            ViewCustomRecipeViewModel viewModel, I18n i18n, boolean embedded) {
        super(new BorderLayout(10, 10));

        this.viewModel = viewModel;
        this.i18n = i18n;
        this.embedded = embedded;
        instructionsArea = embedded ? ClickView.detailArea() : new JTextArea();
        if (embedded) {
            setOpaque(false);
            ingredientsArea.setOpaque(false);
            ingredientsArea.setFont(instructionsArea.getFont());
            ingredientsArea.setForeground(Theme.TEXT);
            ingredientsArea.setAlignmentX(LEFT_ALIGNMENT);
            ingredientsArea.setBorder(instructionsArea.getBorder());
            recipeNameLabel.setFont(Theme.font(recipeNameLabel, Font.BOLD, 20f));
            recipeNameLabel.setForeground(Theme.TEXT);
            errorLabel.setForeground(Theme.DANGER);
        }

        ingredientsArea.setEditable(false);
        instructionsArea.setEditable(false);
        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);

        if (embedded) {
            instructionsArea.getAccessibleContext().setAccessibleName(i18n.text("instructions"));
            add(recipeNameLabel, BorderLayout.NORTH);
            add(createEmbeddedDetails(), BorderLayout.CENTER);
            add(errorLabel, BorderLayout.SOUTH);
        } else {
            ingredientsArea.setLineWrap(true);
            ingredientsArea.setWrapStyleWord(true);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            add(createHeader(), BorderLayout.NORTH);
            add(createContent(), BorderLayout.CENTER);
            add(createFooter(), BorderLayout.SOUTH);
        }

        viewModel.addListener(this);

        stateChanged();
    }

    private JPanel createHeader() {
        final JPanel header = new JPanel(
                new GridLayout(2, 1, 5, 5));

        final JLabel title = new JLabel(
                i18n.text("recipe.details.title"),
                SwingConstants.CENTER);

        recipeNameLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        header.add(title);
        header.add(recipeNameLabel);

        return header;
    }

    private JScrollPane createEmbeddedDetails() {
        final JPanel details = new ScrollablePanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(ClickView.heading(i18n.text("recipe.details.ingredients")));
        details.add(ingredientsArea);
        details.add(Box.createVerticalStrut(12));
        details.add(ClickView.heading(i18n.text("instructions.label")));
        details.add(instructionsArea);
        final JScrollPane scroll = new JScrollPane(details,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    private JPanel createContent() {
        final JPanel content = new JPanel(new GridLayout(1, 2, 10, 10));

        final JScrollPane ingredientsScroll =
                new JScrollPane(ingredientsArea);

        final JScrollPane instructionsScroll =
                new JScrollPane(instructionsArea);

        ingredientsScroll.setBorder(
                BorderFactory.createTitledBorder(
                        i18n.text("recipe.details.ingredients")));

        instructionsScroll.setBorder(
                BorderFactory.createTitledBorder(
                        i18n.text("recipe.details.instructions")));

        content.add(ingredientsScroll);
        content.add(instructionsScroll);

        return content;
    }

    private JPanel createFooter() {
        final JPanel footer = new JPanel(
                new BorderLayout(5, 5));

        errorLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        footer.add(errorLabel, BorderLayout.NORTH);
        final JButton backButton = new JButton(i18n.text("recipe.details.back"));
        backButton.addActionListener(event -> backAction.run());
        footer.add(backButton, BorderLayout.SOUTH);

        return footer;
    }

    @Override
    public void stateChanged() {
        final ViewCustomRecipeState state =
                viewModel.getState();

        recipeNameLabel.setText(embedded ? i18n.text("recipe.details.title") : "");
        ingredientsArea.setText("");
        instructionsArea.setText("");
        errorLabel.setText(embedded ? "" : " ");

        if (state.isViewSuccessful()) {
            recipeNameLabel.setText(
                    i18n.text("recipe.details.name")
                            + ": " + state.getRecipeName());

            instructionsArea.setText(
                    state.getInstructions());

            final StringBuilder ingredientText = new StringBuilder();

            for (RecipeIngredient ingredient : state.getIngredients()) {
                ingredientText.append(ingredient.getIngredient())
                        .append(" - ")
                        .append(ingredient.getAmount())
                        .append(" ")
                        .append(ingredient.getUnit())
                        .append("\n");
            }

            ingredientsArea.setText(ingredientText.toString());

        } else if (!state.getErrorMessage().isEmpty()) {
            errorLabel.setText(
                    i18n.message(state.getErrorMessage()));
        }

        ingredientsArea.setCaretPosition(0);
        instructionsArea.setCaretPosition(0);
    }

    public void setBackAction(Runnable action) {
        this.backAction = action;
    }
}
