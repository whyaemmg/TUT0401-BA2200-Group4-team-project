package org.example.cocktailcraft.use_case.profile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.use_case.session.SessionDataAccessInterface;

public class ProfileInteractor implements ProfileInputBoundary {

    private final ProfileDataAccessInterface userDataAccess;
    private final ProfileCatalogDataAccessInterface catalogDataAccess;
    private final ProfileRecipeDataAccessInterface recipeDataAccess;
    private final SessionDataAccessInterface sessionDataAccess;
    private final ProfileOutputBoundary profilePresenter;

    public ProfileInteractor(
            ProfileDataAccessInterface userDataAccess,
            ProfileCatalogDataAccessInterface catalogDataAccess,
            ProfileRecipeDataAccessInterface recipeDataAccess,
            SessionDataAccessInterface sessionDataAccess,
            ProfileOutputBoundary profilePresenter) {

        this.userDataAccess = userDataAccess;
        this.catalogDataAccess = catalogDataAccess;
        this.recipeDataAccess = recipeDataAccess;
        this.sessionDataAccess = sessionDataAccess;
        this.profilePresenter = profilePresenter;
    }

    @Override
    public void execute(ProfileInputData inputData) {
        final String currentUserId =
                sessionDataAccess.getCurrentUserId();

        if (currentUserId == null || currentUserId.isBlank()) {
            profilePresenter.prepareFailView(
                    "Please log in to view your profile.");
            return;
        }

        if (inputData == null
                || !currentUserId.equals(inputData.getUserId())) {
            profilePresenter.prepareFailView(
                    "Unable to load profile information.");
            return;
        }

        final String requestedUserId = inputData.getUserId();

        final List<String> favouriteNames = new ArrayList<>();
        final List<String> favouriteIds = new ArrayList<>();
        final List<ProfileRecipeSummary> customRecipes = new ArrayList<>();

        try {
            final User user = userDataAccess.get(requestedUserId);

            if (user == null) {
                profilePresenter.prepareFailView(
                        "User account not found.");
                return;
            }

            for (String cocktailId : user.getFavourite()) {
                final Cocktail cocktail =
                        catalogDataAccess.get(cocktailId);

                if (cocktail != null) {
                    favouriteIds.add(cocktailId);
                    favouriteNames.add(cocktail.getName());
                }
            }

            for (CustomRecipe recipe :
                    recipeDataAccess.findByOwnerId(requestedUserId)) {

                customRecipes.add(new ProfileRecipeSummary(
                        recipe.getId(),
                        recipe.getName()
                ));
            }

            final ProfileOutputData outputData = new ProfileOutputData(
                    user.getName(),
                    favouriteIds,
                    favouriteNames,
                    customRecipes
            );

            profilePresenter.prepareSuccessView(outputData);

        } catch (IOException | RuntimeException exception) {
            profilePresenter.prepareFailView(
                    "Unable to load profile information.");
        }
    }
}
