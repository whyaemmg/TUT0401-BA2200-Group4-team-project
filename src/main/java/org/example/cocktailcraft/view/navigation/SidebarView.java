package org.example.cocktailcraft.view.navigation;

import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.style.Theme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Dark left-hand navigation shared by the home, profile and recipe editor pages. */
public class SidebarView extends JPanel {
    /** Destinations reachable from the sidebar. */
    public enum Destination {
        EXPLORE, FAVOURITES, RECIPES, PROFILE
    }

    private final Map<Destination, JButton> buttons = new EnumMap<>(Destination.class);
    private final Map<Destination, Runnable> actions = new EnumMap<>(Destination.class);
    private final I18n i18n;
    private final JLabel userLabel = new JLabel();
    private final JLabel languageLabel;
    private boolean signedIn;

    public SidebarView(I18n i18n) {
        super(new BorderLayout());
        this.i18n = i18n;
        setBackground(Theme.PRIMARY);
        setPreferredSize(new Dimension(200, 600));
        setBorder(BorderFactory.createEmptyBorder(22, 0, 20, 0));

        JLabel logo = new JLabel("CocktailCraft");
        logo.setForeground(Color.WHITE);
        logo.setFont(Theme.font(logo, Font.BOLD, 19f));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 22, 24, 12));
        add(logo, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        addButton(nav, Destination.EXPLORE, i18n.text("nav.explore"));
        addButton(nav, Destination.FAVOURITES, i18n.text("profile.favourites"));
        addButton(nav, Destination.RECIPES, i18n.text("nav.recipes"));
        addButton(nav, Destination.PROFILE, i18n.text("profile"));
        add(nav, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 12));
        languageLabel = new JLabel(i18n.text("language.current", i18n.getLanguage()));
        for (JLabel label : new JLabel[] {languageLabel, userLabel}) {
            label.setForeground(Theme.SIDEBAR_TEXT);
            label.setFont(Theme.font(label, Font.PLAIN, 13f));
            footer.add(label);
            footer.add(Box.createVerticalStrut(6));
        }
        add(footer, BorderLayout.SOUTH);
        setSignedInUser(null);
        setActive(Destination.EXPLORE);
    }

    private void addButton(JPanel nav, Destination destination, String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics graphics) {
                graphics.setColor(getBackground());
                graphics.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(graphics);
                if (isFocusOwner()) {
                    graphics.setColor(Theme.ACCENT);
                    graphics.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
                }
            }
        };
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusable(true);
        button.setFocusPainted(false);
        button.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                button.repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                button.repaint();
            }
        });
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(Theme.font(button, Font.PLAIN, 14f));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.addActionListener(event -> {
            Runnable action = actions.get(destination);
            if (action != null) {
                action.run();
            }
        });
        buttons.put(destination, button);
        nav.add(button);
    }

    public void setAction(Destination destination, Runnable action) {
        actions.put(destination, action);
        updateEnabled();
    }

    /** Highlights the page currently shown, or none when given null. */
    public void setActive(Destination active) {
        buttons.forEach((destination, button) -> {
            boolean on = destination == active;
            button.setBackground(on ? Theme.PRIMARY_LIGHT : Theme.PRIMARY);
            button.setForeground(on ? Color.WHITE : Theme.SIDEBAR_TEXT);
            button.setFont(button.getFont().deriveFont(on ? Font.BOLD : Font.PLAIN));
            button.setBorder(on
                    ? BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.ACCENT),
                            BorderFactory.createEmptyBorder(10, 18, 10, 12))
                    : BorderFactory.createEmptyBorder(10, 22, 10, 12));
        });
    }

    /** Shows who is signed in. Pages that need an account are disabled while nobody is. */
    public void setSignedInUser(String username) {
        signedIn = username != null;
        userLabel.setText(signedIn ? i18n.text("nav.signed.in", username) : i18n.text("nav.guest"));
        updateEnabled();
    }

    private void updateEnabled() {
        buttons.forEach((destination, button) -> button.setEnabled(destination == Destination.EXPLORE
                ? actions.containsKey(destination)
                : signedIn && actions.containsKey(destination)));
    }
}
