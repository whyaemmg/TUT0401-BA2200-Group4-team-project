package org.example.cocktailcraft.view.click;

import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.view.ingredient_information.IngredientInformationView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.ScrollablePanel;
import org.example.cocktailcraft.view.style.Theme;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;

import org.example.cocktailcraft.interface_adapter.click.ClickViewModel;
import org.example.cocktailcraft.interface_adapter.click.ClickViewModelListener;
import org.example.cocktailcraft.interface_adapter.click.ClickState;

public class ClickView extends JPanel implements ClickViewModelListener {
    private final I18n i18n;
    private final ClickViewModel clickViewModel;
    private final JLabel title;
    private final JLabel errorLabel;
    private final JTextArea ingredientsArea;
    private final JTextArea instructionsArea;
    private final JPanel details = new ScrollablePanel();
    private IngredientInformationView ingredientInformationView;
    private boolean catalogDetailsLoaded;

    public ClickView(ClickViewModel clickViewModel) {
        this(clickViewModel, new I18n(Language.ENGLISH));
    }

    public ClickView(ClickViewModel clickViewModel, I18n i18n) {
        this.i18n = i18n;
        this.clickViewModel = clickViewModel;
        this.clickViewModel.addListener(this);
        setLayout(new BorderLayout(10, 6));
        setOpaque(false);

        title = new JLabel(i18n.text("details"));
        title.setFont(Theme.font(title, Font.BOLD, 20f));
        title.setForeground(Theme.TEXT);
        ingredientsArea = detailArea();
        instructionsArea = detailArea();
        errorLabel = new JLabel();
        errorLabel.setForeground(Theme.DANGER);
        instructionsArea.getAccessibleContext().setAccessibleName(i18n.text("instructions"));

        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(heading(i18n.text("ingredients.label")));
        details.add(ingredientsArea);
        details.add(Box.createVerticalStrut(12));
        details.add(heading(i18n.text("instructions.label")));
        details.add(instructionsArea);
        JScrollPane scroll = new JScrollPane(details,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        add(title, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(errorLabel, BorderLayout.SOUTH);
        stateChanged();
    }

    /** Creates a read-only, borderless, wrapping text block for recipe details. */
    public static JTextArea detailArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        area.setFont(Theme.font(new JLabel(), Font.PLAIN, 14f));
        area.setForeground(Theme.TEXT);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    /** Creates a small muted section heading such as "Ingredients". */
    public static JLabel heading(String text) {
        JLabel heading = new JLabel(text);
        heading.setFont(Theme.font(heading, Font.BOLD, 13f));
        heading.setForeground(Theme.MUTED);
        heading.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        return heading;
    }

    /** Replaces the default "details" heading, for example with the selected cocktail's name. */
    public void setTitle(String text) {
        title.setText(text);
    }

    public void setTitleVisible(boolean visible) {
        title.setVisible(visible);
    }

    public void setIngredientInformationView(IngredientInformationView view) {
        ingredientInformationView = view;
        details.add(view, 2);
    }

    public void clearCatalogIngredients() {
        catalogDetailsLoaded = false;
        if (ingredientInformationView != null) {
            ingredientInformationView.setIngredients(List.of());
        }
    }

    public void setCatalogIngredients(List<RecipeIngredient> ingredients) {
        if (catalogDetailsLoaded && ingredientInformationView != null) {
            ingredientInformationView.setIngredients(ingredients);
        }
    }

    public void closeIngredientInformation() {
        if (ingredientInformationView != null) {
            ingredientInformationView.clearLookup();
        }
    }

    @Override
    public void stateChanged() {
        ClickState state = clickViewModel.getState();
        String error = state.getCocktailError();
        if (error != null) {
            clearCatalogIngredients();
            errorLabel.setText(i18n.message(error));
            ingredientsArea.setText("");
            instructionsArea.setText("");
        } else {
            catalogDetailsLoaded = true;
            errorLabel.setText("");
            List<String> ingredients = state.getIngredients();
            ingredientsArea.setText(String.join("\n", ingredients));
            instructionsArea.setText(state.getInstructions());
            instructionsArea.setCaretPosition(0);
        }
    }
}
