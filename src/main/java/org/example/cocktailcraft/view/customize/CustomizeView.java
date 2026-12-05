package org.example.cocktailcraft.view.customize;

import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.Theme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeState;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeViewModel;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeViewModelListener;
import org.example.cocktailcraft.interface_adapter.customize.CustomizeController;

public class CustomizeView extends JPanel implements CustomizeViewModelListener {

    private final I18n i18n;
    private final CustomizeViewModel viewModel;

    private final CustomizeController controller;

    private final Supplier<String> currentUserId;

    private final JTextField nameInputField = new JTextField(25);
    private final JTextArea instructionsInputArea = new JTextArea(6, 40);

    private final DefaultTableModel ingredientModel;
    private final JTable ingredientTable;
    private final JButton addButton;
    private final JButton removeButton;
    private final JButton saveButton;
    private final JButton cancelButton;

    private final JLabel messageLabel = new JLabel(" ");

    public CustomizeView(
            CustomizeViewModel viewModel,
            CustomizeController controller,
            Supplier<String> currentUserId) {

        this(viewModel, controller, currentUserId, new I18n(Language.ENGLISH));
    }

    public CustomizeView(
            CustomizeViewModel viewModel,
            CustomizeController controller,
            Supplier<String> currentUserId,
            I18n i18n) {

        this.i18n = i18n;
        ingredientModel = new DefaultTableModel(
                new String[] {i18n.text("ingredient"), i18n.text("quantity"), i18n.text("unit")}, 0);
        ingredientTable = new JTable(ingredientModel);
        addButton = new JButton(i18n.text("ingredient.add"));
        removeButton = new JButton(i18n.text("ingredient.remove"));
        saveButton = new JButton(i18n.text("save"));
        cancelButton = new JButton(i18n.text("cancel"));
        this.viewModel = viewModel;
        this.controller = controller;
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout(10, 10));
        JLabel title = new JLabel(i18n.text("customize.title"));
        title.setFont(Theme.font(title, Font.BOLD, 22f));
        header.add(title, BorderLayout.NORTH);
        Theme.stylePrimary(saveButton);
        Theme.styleOutline(cancelButton, Theme.TEXT);
        ingredientTable.setRowHeight(30);
        messageLabel.setForeground(Theme.PRIMARY);

        JPanel namePanel = new JPanel(new BorderLayout(10, 0));
        namePanel.add(new JLabel(i18n.text("recipe.name")), BorderLayout.WEST);
        namePanel.add(nameInputField, BorderLayout.CENTER);

        header.add(namePanel, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        ingredientTable.setFillsViewportHeight(true);
        instructionsInputArea.setLineWrap(true);
        instructionsInputArea.setWrapStyleWord(true);
        instructionsInputArea.getAccessibleContext().setAccessibleName(i18n.text("instructions"));

        JPanel instructionsPanel = new JPanel(new BorderLayout(5, 5));
        JLabel instructionsLabel = new JLabel(i18n.text("instructions.label"));
        instructionsLabel.setLabelFor(instructionsInputArea);
        instructionsPanel.add(instructionsLabel, BorderLayout.NORTH);
        instructionsPanel.add(new JScrollPane(instructionsInputArea), BorderLayout.CENTER);

        JSplitPane recipeEditor = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(ingredientTable),
                instructionsPanel
        );
        recipeEditor.setResizeWeight(0.65);
        add(recipeEditor, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(addButton);
        buttons.add(removeButton);
        buttons.add(cancelButton);
        buttons.add(saveButton);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);

        addButton.addActionListener(event -> {
            if (ingredientTable.isEditing()
                    && !ingredientTable.getCellEditor().stopCellEditing()) {
                return;
            }

            ingredientModel.addRow(new Object[] {"", "", ""});
            messageLabel.setText(" ");
        });

        removeButton.addActionListener(event -> {
            if (ingredientTable.isEditing()
                    && !ingredientTable.getCellEditor().stopCellEditing()) {
                return;
            }

            int[] selectedRows = ingredientTable.getSelectedRows();

            if (selectedRows.length == 0) {
                messageLabel.setText(
                        i18n.text("ingredient.select")
                );
                return;
            }

            for (int index = selectedRows.length - 1; index >= 0; index--) {
                ingredientModel.removeRow(selectedRows[index]);
            }

            messageLabel.setText(" ");
        });
        saveButton.addActionListener(event -> saveRecipe());

        viewModel.addListener(this);
        stateChanged();
    }

    private void saveRecipe() {
        if (ingredientTable.isEditing()
                && !ingredientTable.getCellEditor().stopCellEditing()) {
            return;
        }

        List<RecipeIngredient> ingredients = new ArrayList<>();

        for (int row = 0; row < ingredientModel.getRowCount(); row++) {
            ingredients.add(new RecipeIngredient(
                    getCellText(row, 0),
                    getCellText(row, 1),
                    getCellText(row, 2)
            ));
        }

        CustomizeState state = viewModel.getState();
        state.setName(nameInputField.getText());
        state.setIngredients(ingredients);
        state.setInstructions(instructionsInputArea.getText());
        state.setErrorMessage(null);
        state.setSaved(false);

        controller.execute(
                state.getCustomRecipeId(),
                currentUserId.get(),
                state.getOriginalCocktailId(),
                state.getName(),
                state.getIngredients(),
                state.getInstructions()
        );
    }

    private String getCellText(int row, int column) {
        Object value = ingredientModel.getValueAt(row, column);

        if (value == null) {
            return "";
        }

        return value.toString();
    }

    @Override
    public void stateChanged() {
        CustomizeState state = viewModel.getState();

        if (ingredientTable.isEditing()) {
            ingredientTable.getCellEditor().cancelCellEditing();
        }

        nameInputField.setText(state.getName());
        instructionsInputArea.setText(state.getInstructions());
        instructionsInputArea.setCaretPosition(0);

        ingredientModel.setRowCount(0);

        for (RecipeIngredient ingredient : state.getIngredients()) {
            ingredientModel.addRow(new Object[] {
                    ingredient.getName(),
                    ingredient.getAmount(),
                    ingredient.getUnit()
            });
        }

        if (state.getErrorMessage() != null) {
            messageLabel.setText(i18n.message(state.getErrorMessage()));
        } else if (state.isSaved()) {
            messageLabel.setText(i18n.text("recipe.saved"));
        } else {
            messageLabel.setText(" ");
        }
    }

    public void setCancelAction(Runnable action) {
        cancelButton.addActionListener(event -> {
            if (ingredientTable.isEditing()) {
                ingredientTable.getCellEditor().cancelCellEditing();
            }

            action.run();
        });
    }
}
