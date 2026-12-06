package org.example.cocktailcraft.view.search;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.interface_adapter.search.SearchController;
import org.example.cocktailcraft.interface_adapter.search.SearchState;
import org.example.cocktailcraft.interface_adapter.search.SearchViewModel;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.TextIcon;
import org.example.cocktailcraft.view.style.Theme;
import org.example.cocktailcraft.view.style.WrapLayout;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JPopupMenu;
import javax.swing.JCheckBox;
import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.EnumMap;
import java.util.Set;
import java.util.EnumSet;
import java.util.function.Function;

/**
 * Search bar plus a filter card. Every filter option is a pill that mirrors a check box in the
 * row title's pop-up menu, so both stay in sync.
 */
public class SearchView extends JPanel {
    private static final int FILTER_FIRST_ROW = 1;
    private static final int CARD_PADDING = 14;

    private final Map<Tags.BaseSpirit, JCheckBox> spiritOptions = new EnumMap<>(Tags.BaseSpirit.class);
    private final Map<Tags.Flavor, JCheckBox> flavorOptions = new EnumMap<>(Tags.Flavor.class);
    private final Map<Tags.AlcoholRange, JCheckBox> alcoholOptions = new EnumMap<>(Tags.AlcoholRange.class);
    private final List<Component> filterCard = new ArrayList<>();
    private final Map<JCheckBox, String> pillLabels = new HashMap<>();
    private final SearchViewModel searchViewModel;
    private final I18n i18n;
    private final JTextField nameInputField = new JTextField(22);
    private final JButton searchButton;
    private final JButton spiritSelector;
    private final JButton flavorSelector;
    private final JButton alcoholSelector;
    private final JPanel activeFilters = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 2));
    private SearchController searchController;
    private int nextRow = FILTER_FIRST_ROW;

    public SearchView(SearchViewModel searchViewModel) {
        this(searchViewModel, new I18n(Language.ENGLISH));
    }

    public SearchView(SearchViewModel searchViewModel, I18n i18n) {
        super(new GridBagLayout());
        this.searchViewModel = searchViewModel;
        this.i18n = i18n;
        setOpaque(false);
        searchButton = new JButton(i18n.text("search"));
        Theme.stylePrimary(searchButton);
        nameInputField.getAccessibleContext().setAccessibleName(i18n.text("cocktail.name"));
        nameInputField.setToolTipText(i18n.text("cocktail.name"));
        Theme.placeholder(nameInputField, i18n.text("search.placeholder"));
        nameInputField.setFont(Theme.font(nameInputField, Font.PLAIN, 15f));
        nameInputField.setMinimumSize(new Dimension(0, 40));
        nameInputField.setPreferredSize(new Dimension(nameInputField.getPreferredSize().width, 40));

        GridBagConstraints field = constraints(0, 0, 0, 14, 10);
        field.gridwidth = 2;
        field.weightx = 1;
        field.fill = GridBagConstraints.HORIZONTAL;
        add(nameInputField, field);
        GridBagConstraints searchConstraints = constraints(2, 0, 0, 14, 0);
        searchConstraints.fill = GridBagConstraints.VERTICAL;
        add(searchButton, searchConstraints);

        spiritSelector = addFilterRow("spirits", Tags.BaseSpirit.class, spiritOptions,
                spirit -> i18n.text("spirit." + spirit.name()), Theme.PRIMARY);
        flavorSelector = addFilterRow("flavors", Tags.Flavor.class, flavorOptions,
                flavor -> i18n.text("flavor." + flavor.name()), Theme.FLAVOR_SELECTED);
        alcoholSelector = addFilterRow("alcohol", Tags.AlcoholRange.class, alcoholOptions,
                range -> i18n.text("alcohol." + range.name()), Theme.ACCENT_DARK);
        spiritSelector.setToolTipText(i18n.text("spirits.tooltip"));
        flavorSelector.setToolTipText(i18n.text("flavors.tooltip"));
        alcoholSelector.setToolTipText(i18n.text("alcohol.tooltip"));

        searchButton.setEnabled(false);
        searchButton.addActionListener(event -> search());
        nameInputField.addActionListener(event -> search());

        JLabel activeTitle = new JLabel(i18n.text("filters.active"));
        activeTitle.setForeground(Theme.MUTED);
        GridBagConstraints activeTitleConstraints = constraints(0, nextRow, 8, CARD_PADDING, 10);
        activeTitleConstraints.anchor = GridBagConstraints.WEST;
        add(activeTitle, activeTitleConstraints);
        activeFilters.setOpaque(false);
        GridBagConstraints activeConstraints = constraints(1, nextRow, 8, CARD_PADDING, 10);
        activeConstraints.weightx = 1;
        activeConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(activeFilters, activeConstraints);

        JButton clearButton = new JButton(i18n.text("clear"));
        Theme.styleLink(clearButton);
        clearButton.addActionListener(event -> {
            nameInputField.setText("");
            clearSelections(spiritOptions);
            clearSelections(flavorOptions);
            clearSelections(alcoholOptions);
            spiritSelector.setText(i18n.text("spirits"));
            flavorSelector.setText(i18n.text("flavors"));
            alcoholSelector.setText(i18n.text("alcohol"));
            refreshActiveFilters();
            if (searchController != null) {
                searchController.clear();
            } else {
                searchViewModel.setState(new SearchState());
                searchViewModel.notifyStateChanged();
            }
        });
        GridBagConstraints clearConstraints = constraints(2, nextRow, 8, CARD_PADDING, 0);
        clearConstraints.anchor = GridBagConstraints.EAST;
        add(clearButton, clearConstraints);
        filterCard.add(activeTitle);
        filterCard.add(activeFilters);
        filterCard.add(clearButton);
        refreshActiveFilters();
    }

    private static GridBagConstraints constraints(int x, int y, int top, int bottom, int right) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.insets = new Insets(top, x == 0 && y > 0 ? CARD_PADDING + 2 : 0, bottom,
                x == 2 && y > 0 ? right + CARD_PADDING + 2 : right);
        return constraints;
    }

    private void search() {
        if (searchController != null) {
            searchController.execute(nameInputField.getText(), getSelectedBaseSpirits(),
                    getSelectedFlavors(), getSelectedAlcoholRanges());
        }
    }

    /** Re-runs the current search after a pill changes, or shows every cocktail when nothing is chosen. */
    private void searchAfterChipChange() {
        if (searchController == null) {
            return;
        }
        if (nameInputField.getText().isBlank() && getSelectedBaseSpirits().isEmpty()
                && getSelectedFlavors().isEmpty() && getSelectedAlcoholRanges().isEmpty()) {
            searchController.clear();
        } else {
            search();
        }
    }

    private <T extends Enum<T>> JButton addFilterRow(String key, Class<T> type, Map<T, JCheckBox> options,
                                                    Function<T, String> label, Color selectedColor) {
        String title = i18n.text(key);
        JButton selector = new JButton(i18n.text(key + ".count", (long) type.getEnumConstants().length));
        selector.setFont(Theme.font(selector, Font.BOLD, 13f));
        selector.putClientProperty("JButton.buttonType", "borderless");
        selector.putClientProperty("FlatLaf.style", "foreground: " + Theme.hex(Theme.TEXT)
                + "; focusWidth: 0; innerFocusWidth: 0; margin: 2,0,2,0");
        selector.setHorizontalAlignment(JButton.LEFT);
        selector.setHorizontalTextPosition(JButton.LEADING);
        selector.setIcon(new TextIcon("▾", Theme.font(selector, Font.PLAIN, 12f), Theme.MUTED));
        // Reserve space for the largest count so selecting options cannot grow the row.
        Dimension selectorSize = selector.getPreferredSize();
        selector.setPreferredSize(selectorSize);
        selector.setMinimumSize(selectorSize);
        selector.setText(title);

        JPanel pills = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 3));
        pills.setOpaque(false);
        JPopupMenu dropdown = new JPopupMenu();
        for (T value : type.getEnumConstants()) {
            JCheckBox option = new JCheckBox(label.apply(value));
            String pillText = "alcohol".equals(key) ? i18n.text("alcohol.chip." + value.name()) : label.apply(value);
            JToggleButton pill = new JToggleButton(pillText);
            pill.setToolTipText(label.apply(value));
            pillLabels.put(option, pillText);
            Theme.styleFilterChip(pill, selectedColor);
            options.put(value, option);
            option.addActionListener(event -> {
                long count = options.values().stream().filter(JCheckBox::isSelected).count();
                selector.setText(count == 0 ? title : i18n.text(key + ".count", count));
                pill.setSelected(option.isSelected());
                refreshActiveFilters();
            });
            option.addItemListener(event -> pill.setSelected(option.isSelected()));
            pill.addActionListener(event -> {
                if (option.isSelected() != pill.isSelected()) {
                    option.doClick(0);
                }
                searchAfterChipChange();
            });
            dropdown.add(option);
            pills.add(pill);
        }
        selector.setComponentPopupMenu(dropdown);
        selector.addActionListener(event -> dropdown.show(selector, 0, selector.getHeight()));

        GridBagConstraints titleConstraints = constraints(0, nextRow, nextRow == FILTER_FIRST_ROW ? 12 : 2, 2, 10);
        titleConstraints.anchor = GridBagConstraints.NORTHWEST;
        titleConstraints.fill = GridBagConstraints.HORIZONTAL;
        add(selector, titleConstraints);
        GridBagConstraints pillConstraints = constraints(1, nextRow, nextRow == FILTER_FIRST_ROW ? 10 : 0, 0, 0);
        pillConstraints.gridwidth = 2;
        pillConstraints.weightx = 1;
        pillConstraints.fill = GridBagConstraints.HORIZONTAL;
        pillConstraints.insets.right = CARD_PADDING;
        add(pills, pillConstraints);
        filterCard.add(selector);
        filterCard.add(pills);
        nextRow++;
        return selector;
    }

    private void refreshActiveFilters() {
        activeFilters.removeAll();
        addActiveChips(spiritOptions, Theme.SPIRIT_BACKGROUND, Theme.SPIRIT_TEXT);
        addActiveChips(flavorOptions, Theme.FLAVOR_BACKGROUND, Theme.FLAVOR_TEXT);
        addActiveChips(alcoholOptions, new Color(0xFBE3CB), Theme.ACCENT_DARK);
        if (activeFilters.getComponentCount() == 0) {
            JLabel none = new JLabel(i18n.text("filters.none"));
            none.setForeground(Theme.MUTED);
            activeFilters.add(none);
        }
        activeFilters.revalidate();
        activeFilters.repaint();
    }

    private void addActiveChips(Map<?, JCheckBox> options, Color background, Color foreground) {
        for (JCheckBox option : options.values()) {
            if (option.isSelected()) {
                JLabel chip = Theme.chip(pillLabels.get(option) + "  ✕", background, foreground);
                chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                chip.setToolTipText(i18n.text("filters.remove"));
                chip.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent event) {
                        option.doClick(0);
                        searchAfterChipChange();
                    }
                });
                activeFilters.add(chip);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Rectangle card = null;
        for (Component component : filterCard) {
            card = card == null ? component.getBounds() : card.union(component.getBounds());
        }
        if (card == null || card.isEmpty()) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int top = card.y - CARD_PADDING + 2;
        int height = card.height + CARD_PADDING * 2 - 4;
        g.setColor(Theme.CARD);
        g.fillRoundRect(0, top, getWidth() - 1, height, 16, 16);
        g.setColor(Theme.CARD_BORDER);
        g.drawRoundRect(0, top, getWidth() - 1, height, 16, 16);
        g.dispose();
    }

    private void clearSelections(Map<?, JCheckBox> options) {
        options.values().forEach(option -> option.setSelected(false));
    }

    private <T extends Enum<T>> Set<T> selectedOptions(Class<T> type, Map<T, JCheckBox> options) {
        Set<T> selected = EnumSet.noneOf(type);
        options.forEach((value, option) -> {
            if (option.isSelected()) {
                selected.add(value);
            }
        });
        return Set.copyOf(selected);
    }

    public Set<Tags.BaseSpirit> getSelectedBaseSpirits() {
        return selectedOptions(Tags.BaseSpirit.class, spiritOptions);
    }

    public Set<Tags.Flavor> getSelectedFlavors() {
        return selectedOptions(Tags.Flavor.class, flavorOptions);
    }

    public Set<Tags.AlcoholRange> getSelectedAlcoholRanges() {
        return selectedOptions(Tags.AlcoholRange.class, alcoholOptions);
    }

    public void setSearchController(SearchController searchController) {
        this.searchController = searchController;
        searchButton.setEnabled(searchController != null);
    }
}
