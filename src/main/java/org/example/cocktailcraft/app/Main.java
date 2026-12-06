package org.example.cocktailcraft.app;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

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

        JFrame application = new AppBuilder(language)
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
