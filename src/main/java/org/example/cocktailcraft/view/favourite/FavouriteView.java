package org.example.cocktailcraft.view.favourite;

import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteController;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteState;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteViewModel;
import org.example.cocktailcraft.interface_adapter.favourite.FavouriteViewModelListener;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.style.Theme;
import org.example.cocktailcraft.view.style.TextIcon;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;

/** A wide "♡ Favourite" toggle. The button text stays the heart symbol; the word is drawn as its icon. */
public class FavouriteView extends JPanel implements FavouriteViewModelListener {
    private static final String FILLED = "♥";
    private static final String EMPTY = "♡";

    private final FavouriteViewModel favouriteViewModel;
    private final I18n i18n;
    private final JButton favouriteButton;
    private final JLabel errorLabel;
    private FavouriteController favouriteController = null;
    private User user = null;
    private String cocktailID = null;

    public FavouriteView(FavouriteViewModel favouriteViewModel) {
        this(favouriteViewModel, new I18n(Language.ENGLISH));
    }
    public FavouriteView(FavouriteViewModel favouriteViewModel, I18n i18n) {
        super(new BorderLayout(0, 4));
        this.favouriteViewModel = favouriteViewModel;
        this.i18n = i18n;
        this.favouriteViewModel.addListener(this);
        setOpaque(false);
        errorLabel = new JLabel();
        errorLabel.setForeground(Theme.DANGER);

        favouriteButton = new JButton();
        favouriteButton.setHorizontalTextPosition(SwingConstants.LEADING);
        favouriteButton.setIconTextGap(8);
        Theme.styleOutline(favouriteButton, Theme.ACCENT_DARK);
        favouriteButton.setFont(Theme.font(favouriteButton, Font.BOLD, 15f));
        add(favouriteButton, BorderLayout.CENTER);
        add(errorLabel, BorderLayout.SOUTH);

        favouriteButton.addActionListener(event -> {
            if (favouriteController != null && user != null && cocktailID != null) {
                favouriteController.execute(user, cocktailID);
            }
        });

        favouriteButton.setEnabled(false);
        showFavourite(false);
        stateChanged();
    }

    public void stateChanged() {
        FavouriteState state = favouriteViewModel.getState();
        String error = state.getFavouriteError();
        if (error != null) {
            errorLabel.setText(i18n.message(error));
        } else {
            errorLabel.setText("");
            showFavourite(state.isFavourite());
        }
    }

    private void showFavourite(boolean favourite) {
        favouriteButton.setText(favourite ? FILLED : EMPTY);
        String word = i18n.text(favourite ? "favourite.saved" : "favourite.add");
        favouriteButton.setIcon(new TextIcon(word, Theme.font(favouriteButton, Font.BOLD, 14f)));
        favouriteButton.setToolTipText(word);
        favouriteButton.getAccessibleContext().setAccessibleName(word);
    }

    public void setFavouriteController(FavouriteController controller) {
        this.favouriteController = controller;
        setCurrentCocktail(user, cocktailID);
    }

    public void setUser(User user) {
        setCurrentCocktail(user, cocktailID);
    }

    public void setCurrentCocktail(User user, String cocktailID) {
        this.user = user;
        this.cocktailID = cocktailID;
        errorLabel.setText("");
        favouriteButton.setEnabled(favouriteController != null && user != null && cocktailID != null);
        showFavourite(user != null && cocktailID != null && user.isFavourite(cocktailID));
    }
}
