package org.example.cocktailcraft.view.ingredient_information;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.URI;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationController;
import org.example.cocktailcraft.interface_adapter.ingredient_information.IngredientInformationViewModel;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.style.Theme;

/** Catalog-only ingredient action and its modeless information dialog. */
public final class IngredientInformationView extends JPanel {
    private final IngredientInformationController controller;
    private final IngredientInformationViewModel viewModel;
    private final I18n i18n;
    private final String languageCode;
    private final DateTimeFormatter retryTime;
    private final JButton action;
    private final JPanel content = new JPanel(new BorderLayout(0, 10));
    private final JPanel chooser = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
    private final JComboBox<String> choices = new JComboBox<>();
    private final JLabel chooseLabel = new JLabel();
    private final JButton lookup;
    private final JLabel status = new JLabel();
    private final JPanel articlePanel = new JPanel(new BorderLayout(0, 8));
    private final JTextField title = readOnlyField();
    private final JTextArea excerpt = new JTextArea(7, 42);
    private final JTextField sourceUrl = readOnlyField();
    private final JTextField licenseName = readOnlyField();
    private final JTextField licenseUrl = readOnlyField();
    private final JLabel revision = new JLabel();

    private List<String> ingredientIds = List.of();
    private JDialog dialog;

    public IngredientInformationView(IngredientInformationController controller,
                                     IngredientInformationViewModel viewModel, I18n i18n) {
        super(new FlowLayout(FlowLayout.LEADING, 0, 4));
        this.controller = controller;
        this.viewModel = viewModel;
        this.i18n = i18n;
        languageCode = i18n.getLanguage().getLocale().getLanguage();
        retryTime = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
                .withLocale(i18n.getLanguage().getLocale()).withZone(ZoneId.systemDefault());

        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
        action = new JButton(i18n.text("ingredient.info.action"));
        Theme.styleOutline(action, Theme.PRIMARY);
        action.addActionListener(event -> openDialog());
        add(action);
        setVisible(false);

        lookup = new JButton(i18n.text("ingredient.info.lookup"));
        Theme.stylePrimary(lookup);
        lookup.addActionListener(event -> requestSelectedIngredient());
        buildDialogContent();
        viewModel.addListener(event -> render());
    }

    public void setIngredients(List<RecipeIngredient> ingredients) {
        clearLookup();
        final Map<String, String> supported = new LinkedHashMap<>();
        for (RecipeIngredient ingredient : ingredients) {
            final String id = ingredient.getCatalogId();
            if (controller.supportsIngredient(id)) {
                supported.putIfAbsent(id, ingredient.getName());
            }
        }
        ingredientIds = List.copyOf(supported.keySet());
        choices.removeAllItems();
        supported.values().forEach(choices::addItem);
        setVisible(!ingredientIds.isEmpty());
        render();
    }

    public void clearLookup() {
        final JDialog previous = dialog;
        dialog = null;
        controller.invalidate();
        if (previous != null) {
            previous.dispose();
        }
    }

    private void buildDialogContent() {
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        chooseLabel.setText(i18n.text("ingredient.info.choose"));
        chooseLabel.setLabelFor(choices);
        choices.addActionListener(event -> {
            if (dialog != null) {
                controller.invalidate();
            }
        });
        chooser.add(chooseLabel);
        chooser.add(choices);
        chooser.add(lookup);
        content.add(chooser, BorderLayout.NORTH);
        status.setForeground(Theme.MUTED);
        content.add(status, BorderLayout.SOUTH);

        title.setFont(Theme.font(title, Font.BOLD, 18f));
        title.getAccessibleContext().setAccessibleName(i18n.text("ingredient.info.action"));
        final JPanel heading = new JPanel(new BorderLayout(0, 5));
        heading.add(title, BorderLayout.NORTH);
        final JLabel excerptLabel = new JLabel(i18n.text("ingredient.info.excerpt"));
        excerptLabel.setLabelFor(excerpt);
        heading.add(excerptLabel, BorderLayout.SOUTH);
        articlePanel.add(heading, BorderLayout.NORTH);
        excerpt.setEditable(false);
        excerpt.setLineWrap(true);
        excerpt.setWrapStyleWord(true);
        articlePanel.add(new JScrollPane(excerpt), BorderLayout.CENTER);
        articlePanel.add(attributionPanel(), BorderLayout.SOUTH);
        articlePanel.setVisible(false);
        content.add(articlePanel, BorderLayout.CENTER);
    }

    private JPanel attributionPanel() {
        final JPanel attribution = new JPanel();
        attribution.setLayout(new BoxLayout(attribution, BoxLayout.Y_AXIS));
        attribution.add(new JLabel(i18n.text("ingredient.info.contributors")));
        attribution.add(linkRow("ingredient.info.source", sourceUrl, true));
        licenseName.getAccessibleContext().setAccessibleName(i18n.text("ingredient.info.license"));
        attribution.add(licenseName);
        attribution.add(linkRow("ingredient.info.license", licenseUrl, false));
        attribution.add(revision);
        return attribution;
    }

    private JPanel linkRow(String labelKey, JTextField url, boolean source) {
        final JPanel row = new JPanel(new BorderLayout(8, 0));
        final JButton link = new JButton(i18n.text(labelKey));
        Theme.styleLink(link);
        url.getAccessibleContext().setAccessibleName(i18n.text(labelKey));
        link.addActionListener(event -> {
            final IngredientArticle article = viewModel.getArticle();
            if (article != null) {
                openLink(source ? article.getSourceUrl() : article.getLicenseUrl());
            }
        });
        row.add(link, BorderLayout.WEST);
        row.add(url, BorderLayout.CENTER);
        return row;
    }

    private void openDialog() {
        if (!isShowing() || ingredientIds.isEmpty() || viewModel.isBusy()) {
            return;
        }
        if (dialog != null) {
            dialog.toFront();
            return;
        }
        final JDialog window = new JDialog(SwingUtilities.getWindowAncestor(this),
                i18n.text("ingredient.info.action"), Dialog.ModalityType.MODELESS);
        dialog = window;
        window.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                clearLookup();
            }

            @Override
            public void windowClosed(WindowEvent event) {
                if (dialog == window) {
                    clearLookup();
                }
            }
        });
        window.setContentPane(content);
        chooseLabel.setVisible(ingredientIds.size() > 1);
        choices.setVisible(ingredientIds.size() > 1);
        if (ingredientIds.size() == 1) {
            requestSelectedIngredient();
        }
        render();
        window.setLocationRelativeTo(this);
        window.setVisible(true);
    }

    private void requestSelectedIngredient() {
        final int index = choices.getSelectedIndex();
        if (dialog != null && index >= 0 && index < ingredientIds.size()) {
            controller.request(ingredientIds.get(index), languageCode);
        }
    }

    private void render() {
        final boolean ready = !viewModel.isBusy();
        action.setEnabled(ready && !ingredientIds.isEmpty());
        choices.setEnabled(ready);
        lookup.setEnabled(ready);
        if (dialog == null) {
            return;
        }
        chooser.setVisible(ingredientIds.size() > 1 || viewModel.getFailure() != null);

        final IngredientArticle article = viewModel.getArticle();
        articlePanel.setVisible(article != null);
        if (article != null) {
            title.setText(article.getTitle());
            excerpt.setText(article.getExcerpt());
            excerpt.setCaretPosition(0);
            sourceUrl.setText(article.getSourceUrl().toString());
            sourceUrl.setCaretPosition(0);
            licenseName.setText(article.getLicenseName());
            licenseUrl.setText(article.getLicenseUrl().toString());
            licenseUrl.setCaretPosition(0);
            revision.setText(i18n.text("ingredient.info.revision", Long.toString(article.getRevisionId())));
        }
        status.setText(feedback());
        status.setVisible(!status.getText().isEmpty());
        packDialog();
    }

    private void packDialog() {
        dialog.pack();
        if (dialog.isShowing()) {
            final GraphicsConfiguration screen = dialog.getGraphicsConfiguration();
            final Rectangle bounds = screen.getBounds();
            final Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(screen);
            final int left = bounds.x + insets.left;
            final int top = bounds.y + insets.top;
            final int right = bounds.x + bounds.width - insets.right;
            final int bottom = bounds.y + bounds.height - insets.bottom;
            final int x = Math.max(left, Math.min(dialog.getX(), right - dialog.getWidth()));
            final int y = Math.max(top, Math.min(dialog.getY(), bottom - dialog.getHeight()));
            dialog.setLocation(x, y);
        }
    }

    private String feedback() {
        if (viewModel.isLoading()) {
            return i18n.text("ingredient.info.loading");
        }
        final IngredientInformationException failure = viewModel.getFailure();
        if (failure == null) {
            return "";
        }
        switch (failure.getReason()) {
            case NETWORK_ERROR:
            case TIMEOUT:
                return i18n.text("ingredient.info.network");
            case RATE_LIMITED:
            case SERVICE_UNAVAILABLE:
                try {
                    return failure.getRetryAt()
                            .map(time -> i18n.text("ingredient.info.cooldown", retryTime.format(time)))
                            .orElseGet(() -> i18n.text("ingredient.info.unavailable"));
                } catch (DateTimeException exception) {
                    return i18n.text("ingredient.info.unavailable");
                }
            default:
                return i18n.text("ingredient.info.unavailable");
        }
    }

    private void openLink(URI url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(url);
                return;
            }
        } catch (IOException | UnsupportedOperationException | SecurityException exception) {
            // The URL remains available to copy.
        }
        if (dialog != null) {
            status.setText(i18n.text("ingredient.info.copy.link"));
            status.setVisible(true);
            packDialog();
        }
    }

    private static JTextField readOnlyField() {
        final JTextField field = new JTextField(36);
        field.setEditable(false);
        return field;
    }
}
