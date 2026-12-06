package org.example.cocktailcraft.app;

import java.awt.Dimension;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.language.LanguageSelection;
import org.example.cocktailcraft.view.style.Theme;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        Theme.install();

        Language language = LanguageSelection.choose(null);

        if (language == null) {
            return;
        }

        final AppBuilder builder;
        try {
            final Path accountFile = Path.of(System.getProperty("user.home"), ".cocktailcraft", "users.json");
            builder = new AppBuilder(language, accountFile);
        } catch (UncheckedIOException exception) {
            final I18n i18n = new I18n(language);
            JOptionPane.showMessageDialog(null, i18n.text("message.account.load"),
                    "CocktailCraft", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFrame application = builder
                .addSearchView()
                .addSearchUseCase()
                .addClickUseCase()
                .addFavouriteUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addCustomizeUseCase()
                .addProfileUseCase()
                .addViewCustomRecipeUseCase()
                .addLogoutUseCase()
                .addMainPageView()
                .build();

        application.pack();
        application.setSize(new Dimension(1320, 860));
        application.setMinimumSize(new Dimension(1100, 720));
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
